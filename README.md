# ClubHub — Öğrenci Kulübü Etkinlik ve Bilet Yönetim Sistemi

PostgreSQL ve Java (Swing + JDBC) kullanılarak geliştirilen veritabanı laboratuvarı projesidir. Öğrencilerin kulüp etkinliklerini görüntüleyip bilet satın almasını, iptal etmesini ve yöneticilerin etkinlik/istatistik süreçlerini yönetmesini sağlar.

## Mevcut Durum

* **Veritabanı (`sql/`):**

  * `01_schema.sql`: Hazır (7 tablo, `DOMAIN`, `CHECK`, `ON DELETE RESTRICT/CASCADE`, `SEQUENCE`, `VIEW`, `INDEX`, rol tanımları).

  * `02_data.sql`: Hazır (örnek veriler, sequence senkronizasyonu ve `ANALYZE`).

  * `05_queries.sql`: Hazır (CRUD, arama, `VIEW`, `INDEX`, `UNION`/`EXCEPT`/`INTERSECT`, `GROUP BY + HAVING`).

  * `03_functions.sql` & `04_triggers.sql`: DB ekibi tarafından tamamlanıyor.

* **Java Uygulaması (`src/`):**

  * Altyapı (`config`, `entity`), SHA-256 doğrulamalı giriş (`LoginForm`) ve modernleştirilmiş öğrenci paneli (`UserDashboard`) hazır ve gerçek veritabanına bağlı çalışıyor.

  * Sıradaki adımlar: `AdminDashboard`, `StatsForm` (`AnalyticsRepository`) ve kalan SQL fonksiyon/trigger bağlantıları.

## Kurulum (Local)

1. **Veritabanı:**

   * pgAdmin veya `psql` üzerinde `clubhub` adında boş bir veritabanı oluşturun.

   * Sırasıyla `sql/01_schema.sql` ve `sql/02_data.sql` dosyalarını çalıştırın.

2. **JDBC Sürücüsü:**

   * `postgresql-42.x.x.jar` dosyasını proje içindeki `lib/` klasörüne koyun.

   * IntelliJ IDEA: **File → Project Structure → Libraries → `+` → Java** yolundan `.jar` dosyasını ekleyin.

3. **Bağlantı Ayarı (`db.properties`):**

   * Proje ana dizininde hazır bulunan `db.properties` dosyasını açın ve `db.password` satırını kendi PostgreSQL şifrenizle değiştirin:

     ```properties
     db.url=jdbc:postgresql://localhost:5432/clubhub
     db.user=postgres
     db.password=BURAYA_KENDI_POSTGRES_SIFRENI_YAZ
     ```

   * *(Not: Değişikliğinizi GitHub'a push'lamamaya dikkat edin.)*

4. **Çalıştırma:**

   * `Main.java` dosyasını çalıştırın.

## Test Hesapları

Tüm test hesapları için varsayılan şifre: **`123456`** (SHA-256 hash olarak saklanır).

| Rol | E-posta |
| :--- | :--- |
| **Admin** | `admin@clubhub.yildiz.edu.tr` |
| **Öğrenci (User)** | `ahmet.yilmaz@std.yildiz.edu.tr` |

## Proje Yapısı

```text
├── sql/                 # PostgreSQL şema, veri ve sorgu dosyaları
├── src/
│   ├── config/          # DatabaseConnection, NoticeHelper
│   ├── entity/          # Veritabanı tablolarına karşılık gelen sınıflar
│   ├── repository/      # Saf SQL (JDBC PreparedStatement) katmanı
│   ├── service/         # İş mantığı ve SHA-256 kimlik doğrulama
│   ├── ui/              # Swing ekranları ve ortak UITheme
│   └── Main.java        # Uygulama giriş noktası
├── lib/                 # PostgreSQL JDBC sürücüsü (.jar)
├── db.properties        # Veritabanı bağlantı ayarları
└── logo.png             # Pencere ikonu
```