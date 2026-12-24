-- ============================================================================
-- ClubHub: Trigger Tanımları (Kontenjan, Stok Yönetimi ve Transfer Kontrolü)
-- Dosya: sql/04_triggers.sql
-- İçerik: 3 adet SECURITY DEFINER trigger (Madde 12)
--         1) trg_bilet_turu_kontenjan_kontrol : Bilet türü kontenjan üst sınırı
--         2) trg_bilet_stok_yonetimi          : Satın alma, iptal ve giriş onayı
--         3) trg_bilet_transfer_uygula        : Transfer doğrulama ve sahip devri
-- Duyuru maddeleri: 12, 13
--
-- Kurulum Sırası:
--   01_schema.sql -> 02_data.sql -> 03_functions.sql -> 04_triggers.sql
--
-- Not:
--   * Başarılı işlemlerde RAISE NOTICE ile arayüze bilgi mesajı döndürülür
--     (Java JDBC: NoticeHelper.showWarnings(stmt)).
--   * İş kuralı ihlallerinde RAISE EXCEPTION ile işlem geri alınır (ROLLBACK).
--   * Tüm trigger fonksiyonları, kısıtlı clubhub_user_role oturumlarında yetki
--     hatası (42501) oluşmaması için SECURITY DEFINER + güvenli search_path
--     ile tanımlanmıştır.
-- ============================================================================


-- ============================================================================
-- TRIGGER 1: Bilet Türü Kontenjan Tutarlılığı Kontrolü
-- Tablo : bilet_turleri (BEFORE INSERT OR UPDATE OF kontenjan, etkinlik_id)
-- Amaç  : Bir etkinliğe ait bilet türlerinin kontenjan toplamının,
--         etkinlikler.toplam_kontenjan üst sınırını aşmasını engellemek.
-- ============================================================================

CREATE OR REPLACE FUNCTION fn_trg_bilet_turu_kontenjan_kontrol()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, pg_temp
AS $$
DECLARE
    v_etkinlik_baslik      VARCHAR(150);
    v_etkinlik_kontenjan   INTEGER;
    v_mevcut_toplam        INTEGER;
    v_yeni_toplam          INTEGER;
    v_kalan_tanimlanabilir INTEGER;
BEGIN
    -- Negatif fiyat, geçersiz kontenjan veya kalan_stok değerlerinde
    -- tablo CHECK kısıtlarının doğrudan devreye girmesi için erken çık
    IF NEW.fiyat IS NULL OR NEW.fiyat < 0
       OR NEW.kontenjan IS NULL OR NEW.kontenjan <= 0
       OR NEW.kalan_stok IS NULL OR NEW.kalan_stok < 0
       OR NEW.kalan_stok > NEW.kontenjan THEN
        RETURN NEW;
    END IF;

    -- Eşzamanlı bilet türü eklemelerinde tutarlılık için üst etkinlik satırını kilitle
    SELECT e.baslik, e.toplam_kontenjan
    INTO v_etkinlik_baslik, v_etkinlik_kontenjan
    FROM etkinlikler e
    WHERE e.etkinlik_id = NEW.etkinlik_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Etkinlik bulunamadı (etkinlik_id = %).', NEW.etkinlik_id;
    END IF;

    -- İlgili etkinlikteki diğer bilet türlerinin mevcut kontenjan toplamını hesapla
    IF TG_OP = 'INSERT' THEN
        SELECT COALESCE(SUM(bt.kontenjan), 0)::INTEGER
        INTO v_mevcut_toplam
        FROM bilet_turleri bt
        WHERE bt.etkinlik_id = NEW.etkinlik_id;
    ELSE
        IF NEW.kontenjan = OLD.kontenjan AND NEW.etkinlik_id = OLD.etkinlik_id THEN
            RETURN NEW;
        END IF;

        SELECT COALESCE(SUM(bt.kontenjan), 0)::INTEGER
        INTO v_mevcut_toplam
        FROM bilet_turleri bt
        WHERE bt.etkinlik_id = NEW.etkinlik_id
          AND bt.bilet_turu_id <> OLD.bilet_turu_id;
    END IF;

    v_yeni_toplam := v_mevcut_toplam + NEW.kontenjan;

    IF v_yeni_toplam > v_etkinlik_kontenjan THEN
        RAISE EXCEPTION
            'Kontenjan aşımı: "%" etkinliği için toplam bilet türü kontenjanı (%) etkinlik üst sınırını (%) aşamaz (Mevcut toplam: %, girilen: %).',
            v_etkinlik_baslik, v_yeni_toplam, v_etkinlik_kontenjan, v_mevcut_toplam, NEW.kontenjan;
    END IF;

    v_kalan_tanimlanabilir := v_etkinlik_kontenjan - v_yeni_toplam;

    RAISE NOTICE
        'Bilet türü "%" onaylandı. "%" etkinliği için tanımlanan toplam kontenjan: %/% (Kalan tanımlanabilir: %).',
        NEW.ad, v_etkinlik_baslik, v_yeni_toplam, v_etkinlik_kontenjan, v_kalan_tanimlanabilir;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_bilet_turu_kontenjan_kontrol ON bilet_turleri;

CREATE TRIGGER trg_bilet_turu_kontenjan_kontrol
    BEFORE INSERT OR UPDATE OF kontenjan, etkinlik_id
    ON bilet_turleri
    FOR EACH ROW
    EXECUTE FUNCTION fn_trg_bilet_turu_kontenjan_kontrol();


-- ============================================================================
-- TRIGGER 2: Bilet Satın Alma, İptal ve Giriş Onayı Stok Yönetimi
-- Tablo : biletler (BEFORE INSERT OR UPDATE OF durum)
-- Amaç  :
--   * INSERT                : Etkinlik aktifliğini ve stoğu doğrular,
--                             kalan_stok'u 1 düşürür, RAISE NOTICE döndürür.
--   * UPDATE aktif -> iptal : Tamamlanmamış etkinlikte kalan_stok'u 1 artırır,
--                             RAISE NOTICE döndürür.
--   * UPDATE aktif -> kullanildi : Admin giriş onayı (stok değişmez),
--                                  RAISE NOTICE döndürür.
--   * Geçersiz geçişler (iptal -> *, kullanildi -> *) RAISE EXCEPTION ile engellenir.
-- ============================================================================

CREATE OR REPLACE FUNCTION fn_trg_bilet_stok_yonetimi()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, pg_temp
AS $$
DECLARE
    v_tur_ad          VARCHAR(50);
    v_tur_fiyat       NUMERIC(10, 2);
    v_kalan_stok      INTEGER;
    v_etkinlik_baslik VARCHAR(150);
    v_etkinlik_durum  VARCHAR(20);
BEGIN
    IF TG_OP = 'INSERT' THEN
        -- Geçersiz tutar veya geçersiz durum değerlerinde CHECK kısıtlarının
        -- doğrudan devreye girmesi için erken çık
        IF NEW.odenen_tutar IS NOT NULL AND NEW.odenen_tutar < 0 THEN
            RETURN NEW;
        END IF;

        IF NEW.durum IS NULL OR NEW.durum NOT IN ('aktif', 'kullanildi', 'iptal') THEN
            RETURN NEW;
        END IF;

        IF NEW.durum <> 'aktif' THEN
            RAISE EXCEPTION 'Yeni oluşturulan bilet yalnızca "aktif" durumunda olabilir (girilen: %).', NEW.durum;
        END IF;

        -- İlgili bilet türünü eşzamanlı satışlara karşı kilitle ve etkinlik durumunu oku
        SELECT bt.ad, bt.fiyat, bt.kalan_stok, e.baslik, e.durum
        INTO v_tur_ad, v_tur_fiyat, v_kalan_stok, v_etkinlik_baslik, v_etkinlik_durum
        FROM bilet_turleri bt
        JOIN etkinlikler e ON e.etkinlik_id = bt.etkinlik_id
        WHERE bt.bilet_turu_id = NEW.bilet_turu_id
        FOR UPDATE OF bt;

        IF NOT FOUND THEN
            RAISE EXCEPTION 'Geçersiz bilet türü (bilet_turu_id = %).', NEW.bilet_turu_id;
        END IF;

        IF v_etkinlik_durum <> 'aktif' THEN
            RAISE EXCEPTION '"%" etkinliği aktif olmadığı için (durum: %) bilet satın alınamaz.',
                v_etkinlik_baslik, v_etkinlik_durum;
        END IF;

        IF v_kalan_stok <= 0 THEN
            RAISE EXCEPTION '"%" etkinliğinin "%" bilet türünde kontenjan dolmuştur!',
                v_etkinlik_baslik, v_tur_ad;
        END IF;

        IF NEW.odenen_tutar IS NULL THEN
            NEW.odenen_tutar := v_tur_fiyat;
        END IF;

        UPDATE bilet_turleri
        SET kalan_stok = kalan_stok - 1
        WHERE bilet_turu_id = NEW.bilet_turu_id
        RETURNING kalan_stok INTO v_kalan_stok;

        RAISE NOTICE
            'Bilet % ("%" - %) başarıyla oluşturuldu. Kalan stok: %.',
            NEW.bilet_kodu, v_etkinlik_baslik, v_tur_ad, v_kalan_stok;

        RETURN NEW;
    END IF;

    -- TG_OP = 'UPDATE' (yalnızca durum sütunu değiştiğinde işlem yap)
    IF NEW.durum IS NOT DISTINCT FROM OLD.durum THEN
        RETURN NEW;
    END IF;

    -- Geçersiz durum değerlerini tablo CHECK / NOT NULL kısıtına bırak
    IF NEW.durum IS NULL OR NEW.durum NOT IN ('aktif', 'kullanildi', 'iptal') THEN
        RETURN NEW;
    END IF;

    -- İptal edilmiş veya kullanılmış biletlerin durumu değiştirilemez
    IF OLD.durum = 'iptal' THEN
        RAISE EXCEPTION 'İptal edilmiş bilet (%) tekrar "%" durumuna alınamaz.', OLD.bilet_kodu, NEW.durum;
    END IF;

    IF OLD.durum = 'kullanildi' THEN
        RAISE EXCEPTION 'Kullanılmış bilet (%) iptal edilemez veya yeniden aktif yapılamaz.', OLD.bilet_kodu;
    END IF;

    -- Bu noktada OLD.durum = 'aktif' ve NEW.durum IN ('iptal', 'kullanildi')
    SELECT bt.ad, bt.kalan_stok, e.baslik, e.durum
    INTO v_tur_ad, v_kalan_stok, v_etkinlik_baslik, v_etkinlik_durum
    FROM bilet_turleri bt
    JOIN etkinlikler e ON e.etkinlik_id = bt.etkinlik_id
    WHERE bt.bilet_turu_id = OLD.bilet_turu_id
    FOR UPDATE OF bt;

    IF NEW.durum = 'iptal' THEN
        IF v_etkinlik_durum = 'tamamlandi' THEN
            RAISE EXCEPTION 'Tamamlanmış "%" etkinliğine ait bilet (%) iptal edilemez.',
                v_etkinlik_baslik, OLD.bilet_kodu;
        END IF;

        UPDATE bilet_turleri
        SET kalan_stok = LEAST(kalan_stok + 1, kontenjan)
        WHERE bilet_turu_id = OLD.bilet_turu_id
        RETURNING kalan_stok INTO v_kalan_stok;

        RAISE NOTICE
            'Bilet % ("%" - %) iptal edildi. Kontenjan iade edildi, güncel kalan stok: %.',
            OLD.bilet_kodu, v_etkinlik_baslik, v_tur_ad, v_kalan_stok;

        RETURN NEW;
    END IF;

    -- NEW.durum = 'kullanildi' (Admin giriş onayı — stok değişmez)
    IF current_setting('role', true) = 'clubhub_user_role' THEN
        RAISE EXCEPTION 'Bilet giriş onayı (kullanildi) yalnızca admin tarafından yapılabilir.';
    END IF;

    IF v_etkinlik_durum = 'iptal' THEN
        RAISE EXCEPTION 'İptal edilmiş "%" etkinliğine ait bilet (%) onaylanamaz.',
            v_etkinlik_baslik, OLD.bilet_kodu;
    END IF;

    RAISE NOTICE
        'Bilet % ("%" - %) giriş için onaylandı (durum: kullanildi).',
        OLD.bilet_kodu, v_etkinlik_baslik, v_tur_ad;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_bilet_stok_yonetimi ON biletler;

CREATE TRIGGER trg_bilet_stok_yonetimi
    BEFORE INSERT OR UPDATE OF durum
    ON biletler
    FOR EACH ROW
    EXECUTE FUNCTION fn_trg_bilet_stok_yonetimi();


-- ============================================================================
-- TRIGGER 3: Bilet Transferi Doğrulama ve Sahip Devri
-- Tablo : bilet_transferleri (BEFORE INSERT)
-- Amaç  : Transfer kaydı eklendiğinde biletin mevcut sahibe ait olduğunu,
--         'aktif' durumda olduğunu ve etkinliğin 'aktif' olduğunu doğrular;
--         biletler.kullanici_id değerini yeni sahibe günceller ve RAISE NOTICE döner.
-- ============================================================================

CREATE OR REPLACE FUNCTION fn_trg_bilet_transfer_uygula()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, pg_temp
AS $$
DECLARE
    v_bilet_kodu       VARCHAR(30);
    v_mevcut_sahip_id  INTEGER;
    v_bilet_durum      VARCHAR(20);
    v_etkinlik_baslik  VARCHAR(150);
    v_etkinlik_durum   VARCHAR(20);
    v_yeni_sahip_ad    TEXT;
    v_yeni_sahip_rol   VARCHAR(20);
BEGIN
    IF NEW.onceki_kullanici_id = NEW.yeni_kullanici_id THEN
        RAISE EXCEPTION 'Kullanıcı kendi biletini kendisine devredemez.';
    END IF;

    -- Eşzamanlı transfer/iptal çakışmalarını önlemek için bilet satırını kilitle
    SELECT b.bilet_kodu, b.kullanici_id, b.durum, e.baslik, e.durum
    INTO v_bilet_kodu, v_mevcut_sahip_id, v_bilet_durum, v_etkinlik_baslik, v_etkinlik_durum
    FROM biletler b
    JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id
    JOIN etkinlikler e    ON e.etkinlik_id    = bt.etkinlik_id
    WHERE b.bilet_id = NEW.bilet_id
    FOR UPDATE OF b;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Devredilmek istenen bilet bulunamadı (bilet_id = %).', NEW.bilet_id;
    END IF;

    IF v_mevcut_sahip_id <> NEW.onceki_kullanici_id THEN
        RAISE EXCEPTION 'Bilet (%) gönderen kullanıcıya ait değil; transfer reddedildi.', v_bilet_kodu;
    END IF;

    IF v_bilet_durum <> 'aktif' THEN
        RAISE EXCEPTION 'Yalnızca aktif durumdaki biletler devredilebilir (bilet: %, mevcut durum: %).',
            v_bilet_kodu, v_bilet_durum;
    END IF;

    IF v_etkinlik_durum <> 'aktif' THEN
        RAISE EXCEPTION '"%" etkinliği aktif olmadığı için (durum: %) bilet transferi yapılamaz.',
            v_etkinlik_baslik, v_etkinlik_durum;
    END IF;

    SELECT (u.ad || ' ' || u.soyad), u.rol
    INTO v_yeni_sahip_ad, v_yeni_sahip_rol
    FROM kullanicilar u
    WHERE u.kullanici_id = NEW.yeni_kullanici_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Hedef kullanıcı bulunamadı (kullanici_id = %).', NEW.yeni_kullanici_id;
    END IF;

    IF v_yeni_sahip_rol <> 'user' THEN
        RAISE EXCEPTION 'Bilet yalnızca öğrenci (user) hesaplarına devredilebilir.';
    END IF;

    -- Biletin güncel sahibini yeni kullanıcıya aktar
    -- (Trigger 2 yalnızca durum sütununu izlediği için yeniden tetiklenmez)
    UPDATE biletler
    SET kullanici_id = NEW.yeni_kullanici_id
    WHERE bilet_id = NEW.bilet_id;

    RAISE NOTICE
        'Bilet % ("%") başarıyla % adına devredildi.',
        v_bilet_kodu, v_etkinlik_baslik, v_yeni_sahip_ad;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_bilet_transfer_uygula ON bilet_transferleri;

CREATE TRIGGER trg_bilet_transfer_uygula
    BEFORE INSERT
    ON bilet_transferleri
    FOR EACH ROW
    EXECUTE FUNCTION fn_trg_bilet_transfer_uygula();
