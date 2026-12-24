package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection {
    private static String url = "jdbc:postgresql://localhost:5432/clubhub";
    private static String user = "postgres";
    private static String password = "password";
    private static Connection connection = null;
    private static String dbRole = null; // giriş yapılmadıysa null

    static {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            props.load(fis);
            url = props.getProperty("db.url", url);
            user = props.getProperty("db.user", user);
            password = props.getProperty("db.password", password);
        } catch (IOException ignored) {
            // db.properties yoksa varsayılan değerler kullanılır
        }
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, user, password);
            if (dbRole != null) {
                // Rol adı parametre olarak verilemez; yalnızca aşağıdaki iki sabitten biri olabilir.
                try (Statement st = connection.createStatement()) {
                    st.execute("SET ROLE " + dbRole);
                } catch (SQLException ex) {
                    connection.close();
                    throw ex;
                }
            }
        }
        return connection;
    }

    /** Sonraki bağlantılar bu uygulama rolünün PostgreSQL yetkileriyle çalışır. null: giriş yapılmadı. */
    public static void useRoleOf(String rol) {
        if (rol == null) {
            dbRole = null;
        } else {
            dbRole = "admin".equals(rol) ? "clubhub_admin_role" : "clubhub_user_role";
        }
    }
}