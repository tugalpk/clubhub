-- ============================================================================
-- ClubHub: SQL Fonksiyonları (RECORD + CURSOR, Transfer ve Aktivite Özeti)
-- Dosya: sql/03_functions.sql
-- İçerik: 3 adet parametreli PL/pgSQL fonksiyonu (Madde 11)
--         1) fn_kulup_etkinlik_raporu   : Composite TYPE + RECORD + CURSOR
--         2) fn_bilet_transfer_et       : SECURITY DEFINER ile güvenli bilet devri
--         3) fn_ogrenci_aktivite_ozeti  : Tarih aralıklı öğrenci aktivite özeti
-- Duyuru maddeleri: 11, 13
--
-- Kurulum Sırası:
--   01_schema.sql -> 02_data.sql -> 03_functions.sql -> 04_triggers.sql
-- ============================================================================

-- Temiz yeniden kurulum için mevcut fonksiyonları ve bileşik tipi kaldır
DROP FUNCTION IF EXISTS fn_kulup_etkinlik_raporu(INTEGER);
DROP FUNCTION IF EXISTS fn_bilet_transfer_et(INTEGER, INTEGER, VARCHAR, VARCHAR);
DROP FUNCTION IF EXISTS fn_ogrenci_aktivite_ozeti(INTEGER, DATE, DATE);
DROP TYPE IF EXISTS kulup_etkinlik_rapor_tipi CASCADE;


-- ============================================================================
-- 1. FONKSİYON 1: Kulüp Etkinlik Doluluk ve Gelir Raporu (RECORD + CURSOR)
-- Kullanım (JDBC): SELECT * FROM fn_kulup_etkinlik_raporu(?)
-- ============================================================================

-- Dönüş satırlarını tanımlayan bileşik kayıt tipi
CREATE TYPE kulup_etkinlik_rapor_tipi AS (
    etkinlik_id         INTEGER,
    baslik              VARCHAR(150),
    durum               VARCHAR(20),
    toplam_kontenjan    INTEGER,
    satilan_aktif_bilet INTEGER,
    kalan_stok          INTEGER,
    doluluk_orani       NUMERIC(5, 2),
    toplam_gelir        NUMERIC(12, 2),
    ilgi_durumu         VARCHAR(30)
);

CREATE OR REPLACE FUNCTION fn_kulup_etkinlik_raporu(p_kulup_id INTEGER)
RETURNS SETOF kulup_etkinlik_rapor_tipi
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    -- Seçilen kulübün tüm etkinliklerini tarih sırasıyla gezen imleç (CURSOR)
    cur_etkinlikler CURSOR (c_kulup_id INTEGER) FOR
        SELECT
            e.etkinlik_id,
            e.baslik,
            e.durum,
            e.toplam_kontenjan
        FROM etkinlikler e
        WHERE e.kulup_id = c_kulup_id
        ORDER BY e.baslangic_tarihi ASC;

    v_kayit      RECORD;
    v_sonuc      kulup_etkinlik_rapor_tipi;
    v_satilan    INTEGER;
    v_kalan_stok INTEGER;
    v_gelir      NUMERIC(12, 2);
    v_doluluk    NUMERIC(5, 2);
    v_ilgi       VARCHAR(30);
BEGIN
    IF p_kulup_id IS NULL THEN
        RAISE EXCEPTION 'Kulüp kimliği (kulup_id) boş bırakılamaz.';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM kulupler WHERE kulup_id = p_kulup_id) THEN
        RAISE EXCEPTION 'Kulüp bulunamadı (kulup_id = %).', p_kulup_id;
    END IF;

    OPEN cur_etkinlikler(p_kulup_id);
    LOOP
        FETCH cur_etkinlikler INTO v_kayit;
        EXIT WHEN NOT FOUND;

        -- Etkinliğin bilet türlerindeki toplam kalan stoğu hesapla
        SELECT COALESCE(SUM(bt.kalan_stok), 0)::INTEGER
        INTO v_kalan_stok
        FROM bilet_turleri bt
        WHERE bt.etkinlik_id = v_kayit.etkinlik_id;

        -- İptal edilmemiş ('aktif' ve 'kullanildi') bilet sayısı ve toplam gelir
        SELECT
            COUNT(b.bilet_id)::INTEGER,
            COALESCE(SUM(b.odenen_tutar), 0)::NUMERIC(12, 2)
        INTO v_satilan, v_gelir
        FROM bilet_turleri bt
        JOIN biletler b ON b.bilet_turu_id = bt.bilet_turu_id
        WHERE bt.etkinlik_id = v_kayit.etkinlik_id
          AND b.durum IN ('aktif', 'kullanildi');

        IF v_kayit.toplam_kontenjan > 0 THEN
            v_doluluk := LEAST(
                ROUND((v_satilan::NUMERIC / v_kayit.toplam_kontenjan) * 100, 2),
                100.00
            );
        ELSE
            v_doluluk := 0.00;
        END IF;

        IF v_kayit.durum = 'iptal' THEN
            v_ilgi := 'İPTAL EDİLDİ';
        ELSIF v_kayit.durum = 'tamamlandi' THEN
            v_ilgi := 'TAMAMLANDI';
        ELSIF v_kalan_stok = 0 AND v_satilan > 0 THEN
            v_ilgi := 'DOLDU';
        ELSIF v_doluluk >= 50.00 THEN
            v_ilgi := 'YÜKSEK İLGİ';
        ELSIF v_satilan > 0 THEN
            v_ilgi := 'SATIŞTA';
        ELSE
            v_ilgi := 'YENİ AÇILDI';
        END IF;

        v_sonuc.etkinlik_id         := v_kayit.etkinlik_id;
        v_sonuc.baslik              := v_kayit.baslik;
        v_sonuc.durum               := v_kayit.durum;
        v_sonuc.toplam_kontenjan    := v_kayit.toplam_kontenjan;
        v_sonuc.satilan_aktif_bilet := v_satilan;
        v_sonuc.kalan_stok          := v_kalan_stok;
        v_sonuc.doluluk_orani       := v_doluluk;
        v_sonuc.toplam_gelir        := v_gelir;
        v_sonuc.ilgi_durumu         := v_ilgi;

        RETURN NEXT v_sonuc;
    END LOOP;
    CLOSE cur_etkinlikler;

    RETURN;
END;
$$;


-- ============================================================================
-- 2. FONKSİYON 2: Öğrenci Numarası ile Güvenli Bilet Transferi
-- Kullanım (JDBC): SELECT * FROM fn_bilet_transfer_et(?, ?, ?, ?)
-- Not: bilet_transferleri eklemesi trg_bilet_transfer_uygula trigger'ını tetikler;
--      trigger sahiplik/aktiflik kontrolü yapıp biletler.kullanici_id'yi günceller
--      ve arayüze RAISE NOTICE ile bilgi mesajı döndürür.
-- ============================================================================

CREATE OR REPLACE FUNCTION fn_bilet_transfer_et(
    p_bilet_id          INTEGER,
    p_eski_kullanici_id INTEGER,
    p_yeni_ogrenci_no   VARCHAR,
    p_aciklama          VARCHAR DEFAULT NULL
)
RETURNS TABLE (
    transfer_id     INTEGER,
    bilet_kodu      VARCHAR(30),
    onceki_sahip    TEXT,
    yeni_sahip      TEXT,
    transfer_tarihi TIMESTAMP
)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, pg_temp
AS $$
DECLARE
    v_yeni_kullanici_id INTEGER;
    v_onceki_sahip      TEXT;
    v_yeni_sahip        TEXT;
    v_bilet_kodu        VARCHAR(30);
    v_transfer_id       INTEGER;
    v_transfer_tarihi   TIMESTAMP;
BEGIN
    IF p_bilet_id IS NULL OR p_eski_kullanici_id IS NULL THEN
        RAISE EXCEPTION 'Bilet ve gönderen kullanıcı bilgileri boş bırakılamaz.';
    END IF;

    IF p_yeni_ogrenci_no IS NULL OR btrim(p_yeni_ogrenci_no) = '' THEN
        RAISE EXCEPTION 'Hedef öğrenci numarası boş bırakılamaz.';
    END IF;

    -- Hedef kullanıcıyı öğrenci numarasına göre bul (yalnızca öğrenci hesapları)
    SELECT u.kullanici_id, (u.ad || ' ' || u.soyad)
    INTO v_yeni_kullanici_id, v_yeni_sahip
    FROM kullanicilar u
    WHERE u.ogrenci_no = btrim(p_yeni_ogrenci_no)
      AND u.rol = 'user';

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Öğrenci numarası "%" olan kayıtlı öğrenci bulunamadı.', btrim(p_yeni_ogrenci_no);
    END IF;

    IF v_yeni_kullanici_id = p_eski_kullanici_id THEN
        RAISE EXCEPTION 'Biletinizi kendi hesabınıza devredemezsiniz.';
    END IF;

    SELECT (u.ad || ' ' || u.soyad)
    INTO v_onceki_sahip
    FROM kullanicilar u
    WHERE u.kullanici_id = p_eski_kullanici_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Gönderen kullanıcı bulunamadı (kullanici_id = %).', p_eski_kullanici_id;
    END IF;

    SELECT b.bilet_kodu
    INTO v_bilet_kodu
    FROM biletler b
    WHERE b.bilet_id = p_bilet_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Bilet bulunamadı (bilet_id = %).', p_bilet_id;
    END IF;

    -- Transfer kaydını ekle (Trigger 3 sahiplik/aktiflik kontrolü ve biletler güncellemesini yapar)
    INSERT INTO bilet_transferleri AS bt (
        bilet_id,
        onceki_kullanici_id,
        yeni_kullanici_id,
        aciklama
    )
    VALUES (
        p_bilet_id,
        p_eski_kullanici_id,
        v_yeni_kullanici_id,
        NULLIF(btrim(p_aciklama), '')
    )
    RETURNING bt.transfer_id, bt.transfer_tarihi
    INTO v_transfer_id, v_transfer_tarihi;

    RETURN QUERY
    SELECT
        v_transfer_id,
        v_bilet_kodu,
        v_onceki_sahip,
        v_yeni_sahip,
        v_transfer_tarihi;
END;
$$;


-- ============================================================================
-- 3. FONKSİYON 3: Öğrenci Aktivite ve Harcama Özeti
-- Kullanım (JDBC): SELECT * FROM fn_ogrenci_aktivite_ozeti(?, ?, ?)
--                  (Tarih parametreleri NULL verilirse tüm dönemler hesaplanır)
-- ============================================================================

CREATE OR REPLACE FUNCTION fn_ogrenci_aktivite_ozeti(
    p_kullanici_id INTEGER,
    p_baslangic    DATE DEFAULT NULL,
    p_bitis        DATE DEFAULT NULL
)
RETURNS TABLE (
    ogrenci_no              VARCHAR(20),
    ad_soyad                TEXT,
    aktif_bilet_sayisi      INTEGER,
    kullanilan_bilet_sayisi INTEGER,
    iptal_bilet_sayisi      INTEGER,
    giden_transfer          INTEGER,
    gelen_transfer          INTEGER,
    toplam_harcama          NUMERIC(12, 2),
    aktivite_seviyesi       VARCHAR(20)
)
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_ogrenci_no     VARCHAR(20);
    v_ad_soyad       TEXT;
    v_aktif          INTEGER;
    v_kullanilan     INTEGER;
    v_iptal          INTEGER;
    v_giden          INTEGER;
    v_gelen          INTEGER;
    v_harcama        NUMERIC(12, 2);
    v_gecerli_toplam INTEGER;
    v_seviye         VARCHAR(20);
BEGIN
    IF p_kullanici_id IS NULL THEN
        RAISE EXCEPTION 'Kullanıcı kimliği (kullanici_id) boş bırakılamaz.';
    END IF;

    IF p_baslangic IS NOT NULL AND p_bitis IS NOT NULL AND p_bitis < p_baslangic THEN
        RAISE EXCEPTION 'Bitiş tarihi (%) başlangıç tarihinden (%) önce olamaz.', p_bitis, p_baslangic;
    END IF;

    SELECT u.ogrenci_no, (u.ad || ' ' || u.soyad)
    INTO v_ogrenci_no, v_ad_soyad
    FROM kullanicilar u
    WHERE u.kullanici_id = p_kullanici_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Kullanıcı bulunamadı (kullanici_id = %).', p_kullanici_id;
    END IF;

    SELECT
        COUNT(*) FILTER (WHERE b.durum = 'aktif')::INTEGER,
        COUNT(*) FILTER (WHERE b.durum = 'kullanildi')::INTEGER,
        COUNT(*) FILTER (WHERE b.durum = 'iptal')::INTEGER,
        COALESCE(SUM(b.odenen_tutar) FILTER (WHERE b.durum IN ('aktif', 'kullanildi')), 0)::NUMERIC(12, 2)
    INTO v_aktif, v_kullanilan, v_iptal, v_harcama
    FROM biletler b
    WHERE b.kullanici_id = p_kullanici_id
      AND (p_baslangic IS NULL OR b.satin_alma_tarihi::DATE >= p_baslangic)
      AND (p_bitis     IS NULL OR b.satin_alma_tarihi::DATE <= p_bitis);

    SELECT COUNT(*)::INTEGER
    INTO v_giden
    FROM bilet_transferleri tr
    WHERE tr.onceki_kullanici_id = p_kullanici_id
      AND (p_baslangic IS NULL OR tr.transfer_tarihi::DATE >= p_baslangic)
      AND (p_bitis     IS NULL OR tr.transfer_tarihi::DATE <= p_bitis);

    SELECT COUNT(*)::INTEGER
    INTO v_gelen
    FROM bilet_transferleri tr
    WHERE tr.yeni_kullanici_id = p_kullanici_id
      AND (p_baslangic IS NULL OR tr.transfer_tarihi::DATE >= p_baslangic)
      AND (p_bitis     IS NULL OR tr.transfer_tarihi::DATE <= p_bitis);

    v_gecerli_toplam := v_aktif + v_kullanilan;

    IF v_gecerli_toplam >= 4 THEN
        v_seviye := 'Altın';
    ELSIF v_gecerli_toplam >= 2 THEN
        v_seviye := 'Gümüş';
    ELSIF v_gecerli_toplam >= 1 THEN
        v_seviye := 'Bronz';
    ELSE
        v_seviye := 'Yeni Üye';
    END IF;

    RETURN QUERY
    SELECT
        v_ogrenci_no,
        v_ad_soyad,
        v_aktif,
        v_kullanilan,
        v_iptal,
        v_giden,
        v_gelen,
        v_harcama,
        v_seviye;
END;
$$;


-- ============================================================================
-- 4. FONKSİYON VE TİP YETKİLERİ (Madde 13 — Admin ve User Rolleri)
-- ============================================================================

GRANT USAGE ON TYPE kulup_etkinlik_rapor_tipi
    TO clubhub_admin_role, clubhub_user_role;

GRANT EXECUTE ON FUNCTION fn_kulup_etkinlik_raporu(INTEGER)
    TO clubhub_admin_role, clubhub_user_role;

GRANT EXECUTE ON FUNCTION fn_bilet_transfer_et(INTEGER, INTEGER, VARCHAR, VARCHAR)
    TO clubhub_admin_role, clubhub_user_role;

GRANT EXECUTE ON FUNCTION fn_ogrenci_aktivite_ozeti(INTEGER, DATE, DATE)
    TO clubhub_admin_role, clubhub_user_role;
