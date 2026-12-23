package clubhub;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** Veritabanı bağlantısı. Her işlem kendi bağlantısını açar ve try-with-resources ile kapatır. */
public final class Db {

    private Db() {
    }

    public static Connection baglan() throws SQLException {
        Properties ayar = ayarlariOku();
        Properties baglanti = new Properties();
        baglanti.setProperty("user", ayar.getProperty("db.user", ""));
        baglanti.setProperty("password", ayar.getProperty("db.password", ""));
        baglanti.setProperty("connectTimeout", "5");

        Connection con = DriverManager.getConnection(ayar.getProperty("db.url", ""), baglanti);
        Kullanici kullanici = Oturum.kullanici();
        if (kullanici != null) {
            // Girişten sonraki her sorgu admin veya user yetkisiyle çalışır. Rol adı parametre
            // olarak verilemez; kullanıcı girdisi değil, Rol içindeki sabit bir değerdir.
            try (Statement st = con.createStatement()) {
                st.execute("SET ROLE " + kullanici.rol().dbRolu());
            } catch (SQLException e) {
                con.close();
                throw e;
            }
        }
        return con;
    }

    private static Properties ayarlariOku() throws SQLException {
        // Uygulama app/ içinden de, repo kökünden de (IDE) çalıştırılabilir.
        Path dosya = Path.of("db.properties");
        if (!Files.exists(dosya)) {
            dosya = Path.of("app", "db.properties");
        }
        if (!Files.exists(dosya)) {
            throw new SQLException("app/db.properties bulunamadı. db.properties.example dosyasını "
                    + "bu adla kopyalayıp PostgreSQL şifrenizi yazın.");
        }
        Properties ayar = new Properties();
        try (Reader okuyucu = Files.newBufferedReader(dosya)) {
            ayar.load(okuyucu);
        } catch (IOException e) {
            throw new SQLException("app/db.properties okunamadı: " + e.getMessage(), e);
        }
        return ayar;
    }

    /** SQLException'ı ekranda gösterilecek Türkçe mesaja çevirir. */
    public static String mesaj(SQLException e) {
        String kod = e.getSQLState();
        if (kod == null) {
            return e.getMessage();
        }
        return switch (kod) {
            case "08001", "08004", "08006" -> "PostgreSQL'e bağlanılamadı. Sunucunun çalıştığını ve "
                    + "db.properties içindeki adresi kontrol edin.";
            case "28P01", "28000" -> "Veritabanı kullanıcı adı veya şifresi yanlış. db.properties dosyasını kontrol edin.";
            case "3D000" -> "Veritabanı bulunamadı. Önce clubhub veritabanını oluşturun.";
            case "42P01" -> "Tablolar bulunamadı. sql/ klasöründeki dosyaları sırayla çalıştırın.";
            case "42501" -> "Bu işlem için yetkiniz yok.";
            default -> "Veritabanı hatası: " + e.getMessage();
        };
    }
}
