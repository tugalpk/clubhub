-- ============================================================================
-- ClubHub: Örnek Veriler (Seed Data) ve ANALYZE
-- Dosya: sql/02_data.sql
-- İçerik: 7 tablonun her birinde en az 10 tutarlı kayıt, sequence senkronizasyonu
--         ve istatistik güncellemesi (ANALYZE)
-- Duyuru maddeleri: 1, 7
-- Not: Test hesaplarının tamamı için varsayılan düz şifre: "123456"
--      SHA-256('123456') = 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
-- ============================================================================

-- ============================================================================
-- 1. KULLANICILAR (15 kayıt: 2 admin, 13 user)
-- ============================================================================
INSERT INTO kullanicilar (kullanici_id, ogrenci_no, ad, soyad, email, sifre_hash, rol, kayit_tarihi) VALUES
(1,  NULL,       'Selin',  'Kaya',   'admin@clubhub.yildiz.edu.tr',        '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'admin', '2026-09-01 09:00:00'),
(2,  NULL,       'Burak',  'Demir',  'koordinasyon@clubhub.yildiz.edu.tr', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'admin', '2026-09-01 09:15:00'),
(3,  '22011001', 'Ahmet',  'Yılmaz', 'ahmet.yilmaz@std.yildiz.edu.tr',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-10 10:00:00'),
(4,  '22011002', 'Zeynep', 'Arslan', 'zeynep.arslan@std.yildiz.edu.tr',    '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-10 10:20:00'),
(5,  '22011003', 'Mehmet', 'Çelik',  'mehmet.celik@std.yildiz.edu.tr',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-11 11:05:00'),
(6,  '22011004', 'Elif',   'Şahin',  'elif.sahin@std.yildiz.edu.tr',       '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-11 14:30:00'),
(7,  '23011005', 'Can',    'Aydın',  'can.aydin@std.yildiz.edu.tr',        '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-12 09:40:00'),
(8,  '23011006', 'Deniz',  'Öztürk', 'deniz.ozturk@std.yildiz.edu.tr',     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-12 13:15:00'),
(9,  '23011007', 'Emre',   'Yıldız', 'emre.yildiz@std.yildiz.edu.tr',      '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-13 15:00:00'),
(10, '23011008', 'İrem',   'Kılıç',  'irem.kilic@std.yildiz.edu.tr',       '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-14 10:10:00'),
(11, '24011009', 'Mert',   'Koç',    'mert.koc@std.yildiz.edu.tr',         '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-15 11:45:00'),
(12, '24011010', 'Ece',    'Kurt',   'ece.kurt@std.yildiz.edu.tr',         '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-16 16:20:00'),
(13, '24011011', 'Kerem',  'Aksoy',  'kerem.aksoy@std.yildiz.edu.tr',      '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-17 09:30:00'),
(14, '24011012', 'Buse',   'Güneş',  'buse.gunes@std.yildiz.edu.tr',       '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-18 14:00:00'),
(15, '24011013', 'Onur',   'Taş',    'onur.tas@std.yildiz.edu.tr',         '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'user',  '2026-09-19 12:00:00');

-- ============================================================================
-- 2. KULUPLER (10 kayıt)
-- Not: Kulüp 9'un yalnızca tamamlanmış etkinliği var; Kulüp 10'un etkinliği yok.
--      Bu sayede EXCEPT sorgusu ("aktif etkinliği olmayan kulüpler") ve
--      ON DELETE RESTRICT (Kulüp 1 silinemez / Kulüp 10 silinebilir) canlı test edilebilir.
-- ============================================================================
INSERT INTO kulupler (kulup_id, ad, aciklama, kurulus_tarihi, yonetici_id) VALUES
(1,  'YTÜ Bilgisayar ve Bilişim Kulübü',     'Yazılım, veritabanı ve sistem mühendisliği odaklı teknik etkinlikler düzenler.', '2005-10-12', 3),
(2,  'YTÜ Yapay Zeka Kulübü',                'Makine öğrenmesi, derin öğrenme ve veri bilimi atölyeleri gerçekleştirir.',      '2018-03-15', 4),
(3,  'YTÜ IEEE Öğrenci Kolu',                'Elektrik, elektronik ve robotik alanlarında konferans ve yarışmalar düzenler.',  '1998-11-04', 5),
(4,  'YTÜ Girişimcilik ve İnovasyon Kulübü', 'Start-up ekosistemi, yatırımcı buluşmaları ve fikir maratonları organize eder.', '2012-09-20', 6),
(5,  'YTÜ Müzik Kulübü',                     'Kampüs konserleri, akustik geceler ve enstrüman atölyeleri yürütür.',            '1995-10-01', 7),
(6,  'YTÜ Tiyatro Kulübü',                   'Dönem içi sahne oyunları, doğaçlama gösterileri ve drama eğitimleri sunar.',     '1992-02-18', 8),
(7,  'YTÜ Fotoğrafçılık Kulübü',             'Fotoğraf gezileri, sergi organizasyonları ve temel çekim eğitimleri verir.',     '2008-04-10', 9),
(8,  'YTÜ Dağcılık ve Doğa Sporları Kulübü', 'Doğa yürüyüşleri, kampçılık eğitimleri ve tırmanış faaliyetleri düzenler.',      '1999-09-25', 10),
(9,  'YTÜ Satranç Kulübü',                   'Üniversiteler arası satranç turnuvaları ve analiz günleri gerçekleştirir.',      '2003-11-11', 11),
(10, 'YTÜ Sinema Kulübü',                    'Film gösterimleri, yönetmen söyleşileri ve kısa film atölyeleri planlar.',       '2010-10-15', 12);

-- ============================================================================
-- 3. KULUP_UYELIKLERI (18 kayıt)
-- Her kulübün (kulup_id 1..10) tek bir 'baskan'ı vardır ve kulupler.yonetici_id
-- ile birebir eşleşir; uq_kulup_tek_baskan indeksi aynı kulüpte 2. başkanı engeller.
-- ============================================================================
INSERT INTO kulup_uyelikleri (uyelik_id, kulup_id, kullanici_id, gorev, katilim_tarihi) VALUES
(1,  1,  3,  'baskan',  '2023-10-12'),
(2,  2,  4,  'baskan',  '2023-11-04'),
(3,  3,  5,  'baskan',  '2024-02-19'),
(4,  4,  6,  'baskan',  '2023-10-25'),
(5,  5,  7,  'baskan',  '2024-03-08'),
(6,  6,  8,  'baskan',  '2024-09-23'),
(7,  7,  9,  'baskan',  '2024-10-14'),
(8,  8,  10, 'baskan',  '2024-11-02'),
(9,  9,  11, 'baskan',  '2025-02-17'),
(10, 10, 12, 'baskan',  '2025-03-11'),
(11, 1,  4,  'yonetim', '2025-10-05'),
(12, 1,  13, 'uye',     '2025-10-10'),
(13, 2,  3,  'yonetim', '2025-10-08'),
(14, 2,  14, 'uye',     '2025-10-12'),
(15, 3,  15, 'uye',     '2025-10-15'),
(16, 4,  13, 'uye',     '2025-10-18'),
(17, 5,  14, 'yonetim', '2025-10-20'),
(18, 6,  15, 'uye',     '2025-10-22');

-- ============================================================================
-- 4. ETKINLIKLER (12 kayıt: 10 aktif, 2 tamamlandi)
-- Not: Etkinlik 12'nin satılmış bileti yoktur (Admin DELETE demosu için uygun).
-- ============================================================================
INSERT INTO etkinlikler (etkinlik_id, kulup_id, baslik, aciklama, yer, baslangic_tarihi, bitis_tarihi, toplam_kontenjan, durum) VALUES
(1,  1, 'Veri Mühendisliği Zirvesi 2027',        'Modern veri ambarı, ETL ve PostgreSQL mimarileri üzerine sektör buluşması.',  'Davutpaşa Kongre Merkezi',     '2027-01-15 10:00:00', '2027-01-15 17:00:00', 150, 'aktif'),
(2,  1, 'PostgreSQL Performans Atölyesi',        'İndeksleme, EXPLAIN ANALYZE ve sorgu optimizasyonu uygulamalı atölyesi.',      'EEF D-104 Konferans Salonu',   '2027-01-22 14:00:00', '2027-01-22 17:30:00', 60,  'aktif'),
(3,  2, 'Üretken Yapay Zeka Hackathonu',         '36 saatlik büyük dil modeli ve akıllı asistan geliştirme maratonu.',           'YTÜ Teknopark Etkinlik Alanı', '2027-01-29 09:00:00', '2027-01-30 18:00:00', 120, 'aktif'),
(4,  2, 'Derin Öğrenme Semineri',                'Görüntü işleme ve transformer mimarileri üzerine akademik seminer.',           'Davutpaşa Kongre Merkezi',     '2027-02-05 13:00:00', '2027-02-05 16:00:00', 200, 'aktif'),
(5,  3, 'Gömülü Sistemler ve Robotik Günü',      'STM32, ROS2 ve otonom araç prototipleri tanıtım ve atölye günü.',              'EEF B-201 Laboratuvarı',       '2027-02-12 10:00:00', '2027-02-12 16:30:00', 80,  'aktif'),
(6,  4, 'Start-Up Yatırımcı Buluşması',          'Öğrenci girişimlerinin melek yatırımcılara sunum yapacağı networking günü.',   'Yıldız Hamamı Kültür Merkezi', '2027-02-18 15:00:00', '2027-02-18 19:00:00', 100, 'aktif'),
(7,  5, 'Kış Akustik Konser Gecesi',             'Kulüp müzik gruplarının canlı akustik performansları.',                        'Otağ-ı Hümayun Bahçesi',       '2027-02-25 19:00:00', '2027-02-25 22:00:00', 250, 'aktif'),
(8,  6, 'Bir Kış Masalı Tiyatro Gösterimi',      'YTÜ Tiyatro Kulübü oyuncularının iki perdelik dönem oyunu.',                   'Davutpaşa Kongre Merkezi',     '2027-03-04 19:30:00', '2027-03-04 21:30:00', 180, 'aktif'),
(9,  7, 'İstanbul Sokak Fotoğrafçılığı Gezisi',  'Beşiktaş ve Karaköy rotasında rehberli fotoğraf çekim gezisi.',                'Beşiktaş Kampüsü Girişi',      '2027-03-11 09:30:00', '2027-03-11 16:00:00', 40,  'aktif'),
(10, 8, 'Uludağ Sonbahar Doğa Yürüyüşü',         'Günübirlik 12 km orta seviye trekking etkinliği.',                             'Bursa Uludağ Milli Parkı',     '2026-11-14 07:00:00', '2026-11-14 19:00:00', 50,  'tamamlandi'),
(11, 9, 'Güz Dönemi Satranç Turnuvası',          'İsviçre sistemi 6 turluk hızlı satranç kampüs turnuvası.',                     'Öğrenci Merkezi Salon A',      '2026-12-05 10:00:00', '2026-12-05 18:00:00', 64,  'tamamlandi'),
(12, 8, 'Bolu Yedigöller Kamp Tanıtım Toplantısı','Bahar dönemi kampı için malzeme ve rota bilgilendirme toplantısı.',           'Öğrenci Merkezi Salon B',      '2027-03-18 17:00:00', '2027-03-18 19:00:00', 45,  'aktif');

-- ============================================================================
-- 5. BILET_TURLERI (20 kayıt)
-- Tutarlılık kuralı: kalan_stok = kontenjan - (ilgili türdeki 'aktif' + 'kullanildi' bilet sayısı)
-- Demo kolaylığı:
--   * bilet_turu_id = 1  -> kalan_stok = 0 (Kontenjan dolu trigger hata testi)
--   * bilet_turu_id = 14 -> kalan_stok = 1 (Son bilet satış + tükenme testi)
--   * bilet_turu_id = 20 -> 0 bilet satılmış (Etkinlik 12 DELETE testi)
-- ============================================================================
INSERT INTO bilet_turleri (bilet_turu_id, etkinlik_id, ad, fiyat, kontenjan, kalan_stok) VALUES
(1,  1,  'Erken Kayıt',    50.00,  3,   0),
(2,  1,  'Standart',       100.00, 80,  78),
(3,  1,  'VIP',            200.00, 20,  19),
(4,  2,  'Öğrenci',        0.00,   40,  38),
(5,  2,  'Kulüp Üyesi',    0.00,   20,  19),
(6,  3,  'Yarışmacı',      75.00,  90,  87),
(7,  3,  'İzleyici',       0.00,   30,  29),
(8,  4,  'Standart',       0.00,   150, 149),
(9,  4,  'Sertifikalı',    60.00,  50,  49),
(10, 5,  'Atölye Katılım', 80.00,  50,  49),
(11, 5,  'Dinleyici',      0.00,   30,  30),
(12, 6,  'Erken Kayıt',    40.00,  40,  39),
(13, 6,  'Standart',       90.00,  60,  59),
(14, 7,  'Ön Sıra',        150.00, 2,   1),
(15, 7,  'Genel Giriş',    70.00,  200, 199),
(16, 8,  'Öğrenci',        60.00,  150, 149),
(17, 9,  'Gezi Katılım',   120.00, 40,  39),
(18, 10, 'Doğa Yürüyüşü',  250.00, 50,  49),
(19, 11, 'Turnuva Kayıt',  30.00,  64,  63),
(20, 12, 'Ücretsiz Kayıt', 0.00,   45,  45);

-- ============================================================================
-- 6. BILETLER (27 kayıt: 22 aktif, 2 kullanildi, 3 iptal)
-- Not: Transfer edilmiş biletlerin kullanici_id değeri güncel (son) sahibin ID'sidir.
--      Tamamlanan geçmiş etkinliklerin (10 ve 11) biletleri 'kullanildi' durumundadır.
-- ============================================================================
INSERT INTO biletler (bilet_id, bilet_kodu, bilet_turu_id, kullanici_id, odenen_tutar, satin_alma_tarihi, durum) VALUES
(1001, 'CH-01001', 1,  3,  50.00,  '2026-12-01 10:00:00', 'aktif'),
(1002, 'CH-01002', 1,  4,  50.00,  '2026-12-01 10:15:00', 'aktif'),
(1003, 'CH-01003', 1,  5,  50.00,  '2026-12-01 11:00:00', 'aktif'),
(1004, 'CH-01004', 2,  3,  100.00, '2026-12-02 09:30:00', 'aktif'),
(1005, 'CH-01005', 2,  6,  100.00, '2026-12-02 14:20:00', 'aktif'),
(1006, 'CH-01006', 3,  4,  200.00, '2026-12-03 16:00:00', 'aktif'),
(1007, 'CH-01007', 4,  5,  0.00,   '2026-12-04 10:45:00', 'aktif'),
(1008, 'CH-01008', 4,  13, 0.00,   '2026-12-04 11:30:00', 'aktif'),
(1009, 'CH-01009', 5,  14, 0.00,   '2026-12-05 13:00:00', 'aktif'),
(1010, 'CH-01010', 6,  3,  75.00,  '2026-12-06 09:15:00', 'aktif'),
(1011, 'CH-01011', 6,  13, 75.00,  '2026-12-06 10:00:00', 'aktif'),
(1012, 'CH-01012', 6,  15, 75.00,  '2026-12-06 15:40:00', 'aktif'),
(1013, 'CH-01013', 7,  7,  0.00,   '2026-12-07 12:10:00', 'aktif'),
(1014, 'CH-01014', 8,  6,  0.00,   '2026-12-08 14:00:00', 'aktif'),
(1015, 'CH-01015', 9,  13, 60.00,  '2026-12-08 16:30:00', 'aktif'),
(1016, 'CH-01016', 10, 4,  80.00,  '2026-12-09 11:20:00', 'aktif'),
(1017, 'CH-01017', 12, 14, 40.00,  '2026-12-10 09:50:00', 'aktif'),
(1018, 'CH-01018', 13, 3,  90.00,  '2026-12-10 17:10:00', 'aktif'),
(1019, 'CH-01019', 14, 5,  150.00, '2026-12-11 10:05:00', 'aktif'),
(1020, 'CH-01020', 15, 15, 70.00,  '2026-12-11 13:45:00', 'aktif'),
(1021, 'CH-01021', 16, 4,  60.00,  '2026-12-12 15:00:00', 'aktif'),
(1022, 'CH-01022', 17, 6,  120.00, '2026-12-13 11:00:00', 'aktif'),
(1023, 'CH-01023', 2,  8,  100.00, '2026-12-03 10:00:00', 'iptal'),
(1024, 'CH-01024', 9,  9,  60.00,  '2026-12-09 09:30:00', 'iptal'),
(1025, 'CH-01025', 16, 12, 60.00,  '2026-12-13 14:20:00', 'iptal'),
(1026, 'CH-01026', 18, 10, 250.00, '2026-11-05 16:00:00', 'kullanildi'),
(1027, 'CH-01027', 19, 11, 30.00,  '2026-11-28 11:15:00', 'kullanildi');

-- ============================================================================
-- 7. BILET_TRANSFERLERI (10 kayıt)
-- Her transfer kaydının yeni_kullanici_id değeri, ilgili biletin biletler tablosundaki
-- güncel kullanici_id değeriyle birebir tutarlıdır.
-- ============================================================================
INSERT INTO bilet_transferleri (transfer_id, bilet_id, onceki_kullanici_id, yeni_kullanici_id, transfer_tarihi, aciklama) VALUES
(1,  1001, 5,  3,  '2026-12-12 11:00:00', 'Program çakışması nedeniyle arkadaşa devredildi.'),
(2,  1002, 6,  4,  '2026-12-12 14:30:00', 'Kulüp ekip arkadaşına transfer edildi.'),
(3,  1004, 7,  3,  '2026-12-13 10:15:00', 'Sınav hazırlığı sebebiyle devredildi.'),
(4,  1007, 8,  5,  '2026-12-14 16:00:00', 'Laboratuvar dersi çakıştığı için transfer edildi.'),
(5,  1010, 9,  3,  '2026-12-15 12:45:00', 'Hackathon takım değişikliği nedeniyle devredildi.'),
(6,  1011, 3,  13, '2026-12-16 09:20:00', 'Yeni takım üyesine bilet devri yapıldı.'),
(7,  1014, 10, 6,  '2026-12-17 15:10:00', 'Şehir dışı programı nedeniyle devredildi.'),
(8,  1016, 11, 4,  '2026-12-18 18:00:00', 'Atölye kontenjanı sınıf arkadaşına aktarıldı.'),
(9,  1017, 12, 14, '2026-12-19 13:30:00', 'Katılım sağlayamayacağım için devrettim.'),
(10, 1020, 14, 15, '2026-12-20 17:45:00', 'Konser bileti kulüp arkadaşına hediye edildi.');

-- ============================================================================
-- 8. SEQUENCE SENKRONİZASYONU
-- Arayüzden yapılacak ilk INSERT işlemlerinde çakışma olmaması için
-- tüm identity ve açık sequence değerleri mevcut maksimum ID'ye eşitlenir.
-- ============================================================================
SELECT setval(pg_get_serial_sequence('kullanicilar', 'kullanici_id'),        (SELECT MAX(kullanici_id)  FROM kullanicilar));
SELECT setval(pg_get_serial_sequence('kulupler', 'kulup_id'),                (SELECT MAX(kulup_id)      FROM kulupler));
SELECT setval(pg_get_serial_sequence('kulup_uyelikleri', 'uyelik_id'),       (SELECT MAX(uyelik_id)     FROM kulup_uyelikleri));
SELECT setval(pg_get_serial_sequence('bilet_turleri', 'bilet_turu_id'),      (SELECT MAX(bilet_turu_id) FROM bilet_turleri));
SELECT setval(pg_get_serial_sequence('bilet_transferleri', 'transfer_id'),   (SELECT MAX(transfer_id)   FROM bilet_transferleri));

SELECT setval('seq_etkinlik_id', (SELECT MAX(etkinlik_id) FROM etkinlikler));
SELECT setval('seq_bilet_id',    (SELECT MAX(bilet_id)    FROM biletler));
SELECT setval('seq_bilet_kodu',  (SELECT MAX(bilet_id)    FROM biletler));

-- ============================================================================
-- 9. İSTATİSTİK GÜNCELLEME (Madde 7 — EXPLAIN ANALYZE / İndeks Planlayıcısı için)
-- ============================================================================
ANALYZE;
