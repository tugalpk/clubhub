-- ============================================================================
-- ClubHub: Arayüzün Kullandığı Sorgular (CRUD, Arama, View, Index, Küme, HAVING)
-- Dosya: sql/05_queries.sql
-- İçerik: Login, Admin/User CRUD, Sequence ile INSERT, View sorguları,
--         İndeksli parametreli arama + EXPLAIN ANALYZE doğrulaması,
--         EXCEPT / UNION / INTERSECT ve Aggregate + GROUP BY + HAVING raporları
-- Duyuru maddeleri: 4, 5, 6, 7, 8, 9, 10, 11, 13
--
-- Kullanım Notu:
--   * Her sorgu pgAdmin / psql içinde doğrudan seçilip çalıştırılabilir (örnek
--     değerlerle hazırlanmıştır).
--   * Java JDBC (PreparedStatement) için gerekli "?" parametre sırası her
--     sorgunun üstündeki yorum satırında belirtilmiştir.
--   * Değişiklik yapan (INSERT/UPDATE/DELETE) test sorgularını veritabanını
--     bozmadan denemek için BEGIN; ... ROLLBACK; bloğu içinde çalıştırabilirsiniz.
-- ============================================================================


-- ============================================================================
-- 1. KİMLİK DOĞRULAMA VE ROL KONTROLÜ (Madde 13)
-- ============================================================================

-- [Q01] Kullanıcı Girişi (Login — admin / user rol yönlendirmesi)
-- JDBC: WHERE email = lower(?) AND sifre_hash = ?
SELECT
    kullanici_id,
    ogrenci_no,
    ad,
    soyad,
    email,
    rol
FROM kullanicilar
WHERE email = lower('admin@clubhub.yildiz.edu.tr')
  AND sifre_hash = '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92';

-- [Q02] Yeni Öğrenci Kaydı (Register — varsayılan 'user' rolüyle)
-- JDBC: VALUES (?, ?, ?, lower(?), ?, 'user')
INSERT INTO kullanicilar (ogrenci_no, ad, soyad, email, sifre_hash, rol)
VALUES (
    '24011099',
    'Deneme',
    'Öğrenci',
    lower('deneme.ogrenci@std.yildiz.edu.tr'),
    '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92',
    'user'
)
RETURNING kullanici_id, ogrenci_no, ad, soyad, email, rol, kayit_tarihi;


-- ============================================================================
-- 2. TEMEL CRUD İŞLEMLERİ VE SEQUENCE İLE INSERT (Madde 4 & Madde 8)
-- ============================================================================

-- [Q03] Admin — Yeni Etkinlik Ekle (INSERT + Madde 8: seq_etkinlik_id otomatik atanır)
-- JDBC: VALUES (?, ?, ?, ?, ?, ?, ?, 'aktif')
INSERT INTO etkinlikler (
    kulup_id,
    baslik,
    aciklama,
    yer,
    baslangic_tarihi,
    bitis_tarihi,
    toplam_kontenjan,
    durum
)
VALUES (
    1,
    'Bulut Mimarisi ve Docker Atölyesi',
    'Konteyner teknolojileri ve PostgreSQL Docker dağıtımı uygulamalı atölyesi.',
    'EEF D-104 Konferans Salonu',
    TIMESTAMP '2027-03-25 14:00:00',
    TIMESTAMP '2027-03-25 17:00:00',
    75,
    'aktif'
)
RETURNING etkinlik_id, baslik, yer, toplam_kontenjan, durum;

-- [Q04] Admin — Etkinliğe Yeni Bilet Türü Ekle (INSERT)
-- JDBC: VALUES (?, ?, ?, ?, ?)  (ilk açılışta kalan_stok = kontenjan gönderilir)
INSERT INTO bilet_turleri (etkinlik_id, ad, fiyat, kontenjan, kalan_stok)
VALUES (1, 'Öğrenci İndirimli', 75.00, 30, 30)
RETURNING bilet_turu_id, etkinlik_id, ad, fiyat, kontenjan, kalan_stok;

-- [Q05] Admin — Etkinlik Bilgilerini Güncelle (UPDATE)
-- JDBC: SET baslik = ?, aciklama = ?, yer = ?, baslangic_tarihi = ?, bitis_tarihi = ?,
--           toplam_kontenjan = ?, durum = ? WHERE etkinlik_id = ?
UPDATE etkinlikler
SET baslik           = 'PostgreSQL Performans ve İndeksleme Atölyesi',
    aciklama         = 'İndeksleme, EXPLAIN ANALYZE ve sorgu optimizasyonu uygulamalı atölyesi.',
    yer              = 'EEF D-104 Konferans Salonu',
    baslangic_tarihi = TIMESTAMP '2027-01-22 14:00:00',
    bitis_tarihi     = TIMESTAMP '2027-01-22 17:30:00',
    toplam_kontenjan = 70,
    durum            = 'aktif'
WHERE etkinlik_id = 2
RETURNING etkinlik_id, baslik, yer, baslangic_tarihi, bitis_tarihi, toplam_kontenjan, durum;

-- [Q05b] Admin — Etkinlikte Satılmış Geçerli Bilet Sayısı (EventRepository.countActiveTickets)
-- JDBC: WHERE bt.etkinlik_id = ? AND b.durum IN ('aktif', 'kullanildi')
-- Not: Kontenjan güncellenirken satılmış ('aktif' + 'kullanildi') bilet sayısının altına inilmemesi için kullanılır.
SELECT COUNT(*) AS gecerli_bilet_sayisi
FROM biletler b
JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id
WHERE bt.etkinlik_id = 1
  AND b.durum IN ('aktif', 'kullanildi');

-- [Q06] Admin — Etkinlik Sil (DELETE)
-- JDBC: WHERE etkinlik_id = ?
-- Not: etkinlik_id = 12 (hiç bileti satılmamış) başarıyla silinir ve bilet türü CASCADE temizlenir.
--      etkinlik_id = 1  (satılmış bileti var) ON DELETE RESTRICT ile reddedilir.
DELETE FROM etkinlikler
WHERE etkinlik_id = 12
RETURNING etkinlik_id, baslik;

-- [Q07] Admin — Kulüp Sil (DELETE + ON DELETE RESTRICT testi)
-- JDBC: WHERE kulup_id = ?
-- Not: kulup_id = 10 (etkinliği yok) başarıyla silinir; kulup_id = 1 ON DELETE RESTRICT ile engellenir.
DELETE FROM kulupler
WHERE kulup_id = 10
RETURNING kulup_id, ad;

-- [Q08] User — Bilet Satın Al (INSERT + Madde 8: seq_bilet_id ve seq_bilet_kodu otomatik atanır)
-- JDBC: SELECT bt.bilet_turu_id, ?, bt.fiyat ... WHERE bt.bilet_turu_id = ? AND e.durum = 'aktif'
-- Not: 04_triggers.sql yüklendiğinde bu INSERT kontenjan kontrolü/stok düşümü trigger'ını tetikler.
INSERT INTO biletler (bilet_turu_id, kullanici_id, odenen_tutar)
SELECT bt.bilet_turu_id, 7, bt.fiyat
FROM bilet_turleri bt
JOIN etkinlikler e ON e.etkinlik_id = bt.etkinlik_id
WHERE bt.bilet_turu_id = 14
  AND e.durum = 'aktif'
RETURNING bilet_id, bilet_kodu, bilet_turu_id, kullanici_id, odenen_tutar, durum;

-- [Q09] User — Kendi Biletini İptal Et (UPDATE)
-- JDBC: WHERE bilet_id = ? AND kullanici_id = ? AND durum = 'aktif'
UPDATE biletler
SET durum = 'iptal'
WHERE bilet_id = 1013
  AND kullanici_id = 7
  AND durum = 'aktif'
RETURNING bilet_id, bilet_kodu, durum;

-- [Q09b] Admin — Bilet Giriş Onayı (UPDATE: aktif -> kullanildi)
-- JDBC: WHERE bilet_kodu = ? AND durum = 'aktif'
-- Not: 04_triggers.sql yüklendiğinde Trigger 2 stok değiştirmeden onay RAISE NOTICE mesajı üretir.
UPDATE biletler
SET durum = 'kullanildi'
WHERE bilet_kodu = 'CH-01001'
  AND durum = 'aktif'
RETURNING bilet_id, bilet_kodu, durum;

-- [Q10] User — Biletlerimi Listele (idx_biletler_kullanici_durum indeksini kullanır)
-- JDBC: WHERE b.kullanici_id = ? AND b.durum = ?
SELECT
    b.bilet_id,
    b.bilet_kodu,
    e.baslik            AS etkinlik_baslik,
    k.ad                AS kulup_adi,
    bt.ad               AS bilet_turu,
    b.odenen_tutar,
    e.yer,
    e.baslangic_tarihi,
    b.satin_alma_tarihi,
    b.durum
FROM biletler b
JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id
JOIN etkinlikler e    ON e.etkinlik_id    = bt.etkinlik_id
JOIN kulupler k       ON k.kulup_id       = e.kulup_id
WHERE b.kullanici_id = 3
  AND b.durum = 'aktif'
ORDER BY e.baslangic_tarihi ASC;

-- [Q10b] Yardımcı Liste — Kulüp Seçimi (Admin Etkinlik Ekle / Filtre Dropdown)
SELECT kulup_id, ad
FROM kulupler
ORDER BY ad ASC;

-- [Q10c] Yardımcı Liste — Seçilen Etkinliğin Bilet Türleri (Etkinlik Detay & Bilet Al Ekranı)
-- JDBC: WHERE etkinlik_id = ?
SELECT
    bilet_turu_id,
    etkinlik_id,
    ad,
    fiyat,
    kontenjan,
    kalan_stok
FROM bilet_turleri
WHERE etkinlik_id = 1
ORDER BY fiyat ASC;


-- ============================================================================
-- 3. VIEW SORGULARI (Madde 6)
-- ============================================================================

-- [Q11] Arayüz Ana Ekranı: Aktif Etkinlikler Listesi (vw_active_events)
SELECT
    etkinlik_id,
    baslik,
    kulup_adi,
    yer,
    baslangic_tarihi,
    bitis_tarihi,
    toplam_kontenjan,
    toplam_kalan_stok,
    satilan_aktif_bilet,
    en_dusuk_fiyat,
    en_yuksek_fiyat
FROM vw_active_events
ORDER BY baslangic_tarihi ASC;

-- [Q12] Admin İstatistik Paneli: Kulüp Başına Katılım ve Gelir (vw_kulup_katilim_istatistikleri)
SELECT
    katilim_sirasi,
    kulup_id,
    kulup_adi,
    toplam_etkinlik_sayisi,
    aktif_etkinlik_sayisi,
    aktif_katilim_sayisi,
    kullanilan_bilet_sayisi,
    iptal_bilet_sayisi,
    toplam_gelir,
    doluluk_orani_yuzde
FROM vw_kulup_katilim_istatistikleri
ORDER BY katilim_sirasi ASC, kulup_adi ASC;


-- ============================================================================
-- 4. PARAMETRELİ ARAMA VE İNDEKS KULLANIMI (Madde 5 & Madde 7)
-- ============================================================================

-- [Q13] Etkinlik Başlığına Göre Büyük/Küçük Harf Duyarsız Önek Arama
-- Kullanılan indeks: idx_etkinlikler_baslik_lower ON etkinlikler (lower(baslik) text_pattern_ops)
-- JDBC: WHERE lower(e.baslik) LIKE lower(?) || '%'
SELECT
    e.etkinlik_id,
    e.baslik,
    k.ad AS kulup_adi,
    e.yer,
    e.baslangic_tarihi,
    e.toplam_kontenjan,
    e.durum
FROM etkinlikler e
JOIN kulupler k ON k.kulup_id = e.kulup_id
WHERE lower(e.baslik) LIKE lower('veri') || '%'
ORDER BY e.baslangic_tarihi ASC;

-- [Q13b] Admin — Tüm Etkinlikleri Başlık Önekiyle Listeleme (EventRepository.findEvents)
-- Kullanılan indeks: idx_etkinlikler_baslik_lower ON etkinlikler (lower(baslik) text_pattern_ops)
-- JDBC: WHERE lower(baslik) LIKE lower(?) || '%'  (boş string '' verildiğinde tüm etkinlikler gelir)
SELECT
    etkinlik_id,
    kulup_id,
    baslik,
    aciklama,
    yer,
    baslangic_tarihi,
    bitis_tarihi,
    toplam_kontenjan,
    durum
FROM etkinlikler
WHERE lower(baslik) LIKE lower('') || '%'
ORDER BY baslangic_tarihi DESC;

-- [Q14] Mekana ve Başlangıç Tarihine Göre Etkinlik Arama
-- Kullanılan indeks: idx_etkinlikler_yer_tarih ON etkinlikler (yer, baslangic_tarihi)
-- JDBC: WHERE e.yer = ? AND e.baslangic_tarihi >= ?
SELECT
    e.etkinlik_id,
    e.baslik,
    k.ad AS kulup_adi,
    e.yer,
    e.baslangic_tarihi,
    e.bitis_tarihi,
    e.durum
FROM etkinlikler e
JOIN kulupler k ON k.kulup_id = e.kulup_id
WHERE e.yer = 'Davutpaşa Kongre Merkezi'
  AND e.baslangic_tarihi >= TIMESTAMP '2027-01-01 00:00:00'
ORDER BY e.baslangic_tarihi ASC;

-- [Q15] Seçilen Kulüp ve Maksimum Bütçeye Göre Uygun Bilet Türlerini Listeleme (Madde 5)
-- JDBC: WHERE e.durum = 'aktif' AND bt.kalan_stok > 0 AND bt.fiyat <= ?
--         AND (CAST(? AS INTEGER) IS NULL OR k.kulup_id = ?)
SELECT
    e.etkinlik_id,
    e.baslik          AS etkinlik_baslik,
    k.ad              AS kulup_adi,
    bt.bilet_turu_id,
    bt.ad             AS bilet_turu,
    bt.fiyat,
    bt.kalan_stok,
    e.baslangic_tarihi
FROM etkinlikler e
JOIN kulupler k       ON k.kulup_id    = e.kulup_id
JOIN bilet_turleri bt ON bt.etkinlik_id = e.etkinlik_id
WHERE e.durum = 'aktif'
  AND bt.kalan_stok > 0
  AND bt.fiyat <= 100.00
  AND (1 IS NULL OR k.kulup_id = 1)
ORDER BY bt.fiyat ASC, e.baslangic_tarihi ASC;

-- [Q16] Admin — Öğrenci Numarasına Göre Bilet Geçmişi Arama (Madde 5)
-- JDBC: WHERE u.ogrenci_no = ?
SELECT
    u.ogrenci_no,
    u.ad || ' ' || u.soyad AS ogrenci_ad_soyad,
    b.bilet_kodu,
    e.baslik               AS etkinlik_baslik,
    bt.ad                  AS bilet_turu,
    b.odenen_tutar,
    b.satin_alma_tarihi,
    b.durum
FROM kullanicilar u
JOIN biletler b       ON b.kullanici_id   = u.kullanici_id
JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id
JOIN etkinlikler e    ON e.etkinlik_id    = bt.etkinlik_id
WHERE u.ogrenci_no = '22011001'
ORDER BY b.satin_alma_tarihi DESC;

-- [Q17] Madde 7 Doğrulama: EXPLAIN ANALYZE ile İndeks Kullanımını Gösterme
-- Not: 12 satırlık örnek tablo tek disk bloğuna sığdığı için planlayıcı varsayılan olarak
--      Seq Scan seçebilir. SET enable_seqscan = off ile sorgunun tanımlı B-Tree indeksini
--      gerçekten kullanabildiği doğrulanır (LIKE '%veri%' yazılsaydı bu ayarda bile indeks
--      kullanılamazdı).
SET enable_seqscan = off;

-- 1) İfade + önek indeksi (idx_etkinlikler_baslik_lower)
EXPLAIN ANALYZE
SELECT etkinlik_id, baslik, yer, baslangic_tarihi
FROM etkinlikler
WHERE lower(baslik) LIKE lower('veri') || '%';

-- 2) Bileşik indeks (idx_etkinlikler_yer_tarih)
EXPLAIN ANALYZE
SELECT etkinlik_id, baslik, yer, baslangic_tarihi
FROM etkinlikler
WHERE yer = 'Davutpaşa Kongre Merkezi'
  AND baslangic_tarihi >= TIMESTAMP '2027-01-01 00:00:00';

-- 3) Kısmi indeks (idx_etkinlikler_aktif_baslangic)
EXPLAIN ANALYZE
SELECT etkinlik_id, baslik, baslangic_tarihi
FROM etkinlikler
WHERE durum = 'aktif'
  AND baslangic_tarihi >= TIMESTAMP '2027-02-01 00:00:00';

-- 4) Biletler bileşik indeksi (idx_biletler_kullanici_durum)
EXPLAIN ANALYZE
SELECT bilet_id, bilet_kodu, odenen_tutar, satin_alma_tarihi
FROM biletler
WHERE kullanici_id = 3
  AND durum = 'aktif';

RESET enable_seqscan;


-- ============================================================================
-- 5. KÜME OPERATÖRLERİ: EXCEPT, UNION, INTERSECT (Madde 9)
-- ============================================================================

-- [Q18] EXCEPT — Henüz Aktif Etkinliği Bulunmayan (Pasif) Kulüpler (Admin Paneli)
-- Örnek veride beklenen sonuç: Kulüp 9 (YTÜ Satranç) ve Kulüp 10 (YTÜ Sinema)
SELECT
    kulup_id,
    ad AS kulup_adi
FROM kulupler
EXCEPT
SELECT
    k.kulup_id,
    k.ad AS kulup_adi
FROM kulupler k
JOIN etkinlikler e ON e.kulup_id = k.kulup_id
WHERE e.durum = 'aktif'
ORDER BY kulup_id ASC;

-- [Q19] UNION — Bir Öğrencinin Doğrudan Bilet Alımları ve Transfer Geçmişi (User Paneli)
-- JDBC: üç alt sorguda da aynı kullanici_id (?) parametresi verilir (1, 2, 3)
-- Not: Başkasından transferle gelen biletler 'SATIN ALMA' altında tekrar listelenmez.
SELECT
    'SATIN ALMA'::VARCHAR                                      AS islem_turu,
    b.bilet_kodu,
    e.baslik                                                   AS etkinlik_baslik,
    b.satin_alma_tarihi                                        AS islem_tarihi,
    ('Bilet türü: ' || bt.ad || ' (' || b.durum || ')')::TEXT  AS detay
FROM biletler b
JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id
JOIN etkinlikler e    ON e.etkinlik_id    = bt.etkinlik_id
WHERE b.kullanici_id = 3
  AND NOT EXISTS (
      SELECT 1
      FROM bilet_transferleri tr
      WHERE tr.bilet_id = b.bilet_id
        AND tr.yeni_kullanici_id = b.kullanici_id
  )

UNION

SELECT
    'TRANSFER (GİDEN)'::VARCHAR                                AS islem_turu,
    b.bilet_kodu,
    e.baslik                                                   AS etkinlik_baslik,
    tr.transfer_tarihi                                         AS islem_tarihi,
    ('Alıcı: ' || yeni.ad || ' ' || yeni.soyad
        || COALESCE(' - ' || tr.aciklama, ''))::TEXT           AS detay
FROM bilet_transferleri tr
JOIN biletler b       ON b.bilet_id       = tr.bilet_id
JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id
JOIN etkinlikler e    ON e.etkinlik_id    = bt.etkinlik_id
JOIN kullanicilar yeni ON yeni.kullanici_id = tr.yeni_kullanici_id
WHERE tr.onceki_kullanici_id = 3

UNION

SELECT
    'TRANSFER (GELEN)'::VARCHAR                                AS islem_turu,
    b.bilet_kodu,
    e.baslik                                                   AS etkinlik_baslik,
    tr.transfer_tarihi                                         AS islem_tarihi,
    ('Gönderen: ' || eski.ad || ' ' || eski.soyad
        || COALESCE(' - ' || tr.aciklama, ''))::TEXT           AS detay
FROM bilet_transferleri tr
JOIN biletler b       ON b.bilet_id       = tr.bilet_id
JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id
JOIN etkinlikler e    ON e.etkinlik_id    = bt.etkinlik_id
JOIN kullanicilar eski ON eski.kullanici_id = tr.onceki_kullanici_id
WHERE tr.yeni_kullanici_id = 3

ORDER BY islem_tarihi DESC;

-- [Q20] INTERSECT — Hem Bir Kulübe Üye Olan Hem de Geçerli Etkinlik Bileti Bulunan Öğrenciler
SELECT
    u.kullanici_id,
    u.ogrenci_no,
    u.ad || ' ' || u.soyad AS ad_soyad
FROM kullanicilar u
JOIN kulup_uyelikleri ku ON ku.kullanici_id = u.kullanici_id
WHERE u.rol = 'user'

INTERSECT

SELECT
    u.kullanici_id,
    u.ogrenci_no,
    u.ad || ' ' || u.soyad AS ad_soyad
FROM kullanicilar u
JOIN biletler b ON b.kullanici_id = u.kullanici_id
WHERE u.rol = 'user'
  AND b.durum IN ('aktif', 'kullanildi')
ORDER BY kullanici_id ASC;


-- ============================================================================
-- 6. AGGREGATE FONKSİYONLAR, GROUP BY VE HAVING (Madde 10)
-- ============================================================================

-- [Q21] En Aktif Öğrenciler Raporu (Arayüzden minimum geçerli bilet eşiği alır)
-- JDBC: HAVING COUNT(b.bilet_id) >= ?
SELECT
    u.kullanici_id,
    u.ogrenci_no,
    u.ad || ' ' || u.soyad                                                          AS ad_soyad,
    u.email,
    COUNT(b.bilet_id)                                                               AS aktif_bilet_sayisi,
    SUM(b.odenen_tutar)                                                             AS toplam_harcama,
    ROUND(AVG(b.odenen_tutar), 2)                                                   AS ortalama_bilet_tutari,
    MAX(b.satin_alma_tarihi)                                                        AS son_bilet_tarihi,
    DENSE_RANK() OVER (ORDER BY COUNT(b.bilet_id) DESC, SUM(b.odenen_tutar) DESC)   AS aktiflik_sirasi
FROM kullanicilar u
JOIN biletler b ON b.kullanici_id = u.kullanici_id
WHERE u.rol = 'user'
  AND b.durum IN ('aktif', 'kullanildi')
GROUP BY u.kullanici_id, u.ogrenci_no, u.ad, u.soyad, u.email
HAVING COUNT(b.bilet_id) >= 2
ORDER BY aktif_bilet_sayisi DESC, toplam_harcama DESC;

-- [Q22] Yüksek Katılımlı ve Gelirli Kulüpler Raporu (Minimum bilet ve gelir eşiği)
-- JDBC: HAVING COUNT(b.bilet_id) >= ? AND SUM(b.odenen_tutar) >= ?
SELECT
    k.kulup_id,
    k.ad                              AS kulup_adi,
    COUNT(DISTINCT e.etkinlik_id)     AS etkinlik_sayisi,
    COUNT(b.bilet_id)                 AS satilan_aktif_bilet,
    SUM(b.odenen_tutar)               AS toplam_gelir,
    ROUND(AVG(b.odenen_tutar), 2)     AS ortalama_bilet_geliri,
    MIN(b.odenen_tutar)               AS en_dusuk_odeme,
    MAX(b.odenen_tutar)               AS en_yuksek_odeme
FROM kulupler k
JOIN etkinlikler e    ON e.kulup_id       = k.kulup_id
JOIN bilet_turleri bt ON bt.etkinlik_id   = e.etkinlik_id
JOIN biletler b       ON b.bilet_turu_id  = bt.bilet_turu_id
WHERE b.durum IN ('aktif', 'kullanildi')
GROUP BY k.kulup_id, k.ad
HAVING COUNT(b.bilet_id) >= 2
   AND SUM(b.odenen_tutar) >= 100.00
ORDER BY satilan_aktif_bilet DESC, toplam_gelir DESC;


-- ============================================================================
-- 7. SQL FONKSİYON ÇAĞRILARI (Madde 11 — 03_functions.sql)
-- ============================================================================

-- [Q23] Fonksiyon 1 (RECORD + CURSOR): Seçilen Kulübün Etkinlik Doluluk/Gelir Raporu
-- JDBC: SELECT * FROM fn_kulup_etkinlik_raporu(?)
SELECT *
FROM fn_kulup_etkinlik_raporu(1);

-- [Q24] Fonksiyon 2 (SECURITY DEFINER + Trigger 3): Öğrenci Numarası ile Bilet Transferi
-- JDBC: SELECT * FROM fn_bilet_transfer_et(?, ?, ?, ?)
-- Not: Çalıştırıldığında trg_bilet_transfer_uygula tetiklenir ve RAISE NOTICE üretir.
SELECT *
FROM fn_bilet_transfer_et(1004, 3, '22011002', 'Program değişikliği nedeniyle devredildi.');

-- [Q25] Fonksiyon 3: Öğrenci Aktivite ve Harcama Özeti (Tarih aralığı opsiyonel)
-- JDBC: SELECT * FROM fn_ogrenci_aktivite_ozeti(?, ?, ?)
SELECT *
FROM fn_ogrenci_aktivite_ozeti(3, NULL, NULL);
