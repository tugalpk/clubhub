# ClubHub

YTÜ Veritabanı Yönetimi dersi, 4 kişilik grup projesi: öğrenci kulübü etkinlik ve bilet sistemi (PostgreSQL + masaüstü arayüz).
Teslim 3 Ocak 2027 Pazar 21:00 (zip: kod + .sql + PDF rapor). Sunum 4-5 Ocak, Zoom, 15 dk.
Puan: sorgu/fonksiyon/trigger 65, arayüz 25, ER 10. 13 zorunlu madde README.md'de; proje duyurusu bu dosyayla çelişirse duyuru geçerli.

## Kim, ne
- Tuğalp B takımında (uygulama, `app/`). `sql/` A takımının; değiştirmek gerekiyorsa önce Tuğalp'e söyle.
- Teknoloji: Java 21, JavaFX 21 + FXML, JDBC, Maven. ORM yok. Tuğalp Windows kullanıyor.

## Çalışma şekli
- Türkçe konuş. Yalnızca o günün B takımı işini yap; önce plan, onaydan sonra kod.
- Commit ve push'tan önce sor. main'e push yok; branch `app/...`.
- Tablo ve sütun adları onaysız değişmez. Adlar için kaynak `sql/01_schema.sql`.
- SQL'i gerçek veritabanında bir başarılı, bir hatalı örnekle çalıştır ve sonucu göster. Çalıştıramadıysan söyle.
- Her parçadan sonra neden böyle yazıldığını ve sunumda gelebilecek 2-3 soruyu yaz.
- İstenmeyen özellik ekleme; önce 13 madde.

## Uygulama kuralları
- Arayüz sorguları `sql/05_queries.sql` içindeki [Qxx] sorgularından alınır. Kullanıcı girdisi her zaman `PreparedStatement` parametresi.
- Bağlantı bilgileri `app/db.properties` (repoya girmez), örneği `app/db.properties.example`.
- Örnek hesapların şifresi `123456`, `sifre_hash` düz SHA-256 hex.
- Rol kontrolü hem ekranda hem işlem yapılırken yapılır.
- Trigger mesajları: NOTICE `getWarnings()` ile, EXCEPTION `SQLException` ile yakalanıp ekranda gösterilir.

## İş kuralları
- Bir öğrencinin aynı etkinlikte iptal edilmemiş en fazla bir bileti olur (satış ve transferde).
- Etkinliğin ve bilet türünün kontenjanı aşılamaz. İptal edilen bilet silinmez, tekrar aktif yapılmaz.
- Yalnızca aktif bilet transfer edilir. Bileti olan etkinlik silinemez; arayüz anlaşılır mesaj gösterir.
- Katılım, admin'in girişte onayladığı (`kullanildi`) biletlerle sayılır.
- Kalan yer biletlerden hesaplanır.
