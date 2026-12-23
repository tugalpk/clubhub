package config;

import javax.swing.JOptionPane;
import java.sql.SQLWarning;
import java.sql.Statement;

public class NoticeHelper {
    public static void showWarnings(Statement stmt) {
        try {
            SQLWarning warning = stmt.getWarnings();
            while (warning != null) {
                JOptionPane.showMessageDialog(
                        null,
                        warning.getMessage(),
                        "Veritabanı Bildirimi",
                        JOptionPane.INFORMATION_MESSAGE
                );
                warning = warning.getNextWarning();
            }
            stmt.clearWarnings();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}