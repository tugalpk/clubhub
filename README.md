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

  * Yönetim paneli (`AdminDashboard`): etkinlik ekleme/güncelleme/silme, bilet türü ekleme, kulüp silme, öğrenci no ile bilet geçmişi. İstatistikler (`StatsForm`): `VIEW`, `EXCEPT`, `INTERSECT`, `GROUP BY + HAVING` raporları.

  * Girişten sonra bağlantı, kullanıcının rolüne göre `clubhub_admin_role` veya `clubhub_user_role` yetkisiyle çalışır.

  * Sıradaki adımlar: SQL fonksiyonları ve trigger'lar gelince ekran bağlantıları, `UserDashboard`'a "Bilet Transfer Et" butonu.

## Kurulum (Local)

1. **Veritabanı:**

   * pgAdmin veya `psql` üzerinde `clubhub` adında boş bir veritabanı oluşturun.

   * Sırasıyla `sql/01_schema.sql` ve `sql/02_data.sql` dosyalarını çalıştırın.

2. **JDBC Sürücüsü:**

   * `postgresql-42.x.x.jar` dosyasını proje içindeki `lib/` klasörüne koyun.

   * IntelliJ IDEA: **File → Project Structure → Libraries → `+` → Java** yolundan `.jar` dosyasını ekleyin.

3. **Bağlantı Ayarı (`db.properties`):**

   * Proje ana dizinindeki `db.properties.example` dosyasını `db.properties` adıyla kopyalayın ve `db.password` satırına kendi PostgreSQL şifrenizi yazın:

     ```properties
     db.url=jdbc:postgresql://localhost:5432/clubhub
     db.user=postgres
     db.password=BURAYA_KENDI_POSTGRES_SIFRENI_YAZ
     ```

   * *(Not: `db.properties` `.gitignore` içindedir, GitHub'a gitmez.)*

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
├── db.properties.example # Bağlantı ayarı örneği (db.properties olarak kopyalanır)
└── logo.png             # Pencere ikonu
```