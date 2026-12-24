package config;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

import java.sql.SQLException;

/** Veritabanı hatalarını kullanıcıya gösterilecek Türkçe mesaja çevirir. */
public class SqlErrorHelper {

    public static String message(SQLException ex) {
        ServerErrorMessage server = ex instanceof PSQLException pg ? pg.getServerErrorMessage() : null;
        if (server == null) {
            return "Veritabanına ulaşılamadı. PostgreSQL'in çalıştığını ve db.properties ayarlarını kontrol edin.";
        }
        if ("42501".equals(ex.getSQLState())) {
            return "Bu işlem için yetkiniz yok.";
        }
        String constraint = server.getConstraint() == null ? "" : server.getConstraint();
        return switch (constraint) {
            // Silme kısıtları (ON DELETE RESTRICT)
            case "fk_bilet_turu" -> "Bu etkinliğin bilet kaydı var, silinemez.";
            case "fk_etkinlik_kulup" -> "Bu kulübün etkinliği var, silinemez.";
            // Sayı ve tarih kısıtları (CHECK)
            case "chk_etkinlik_kontenjan" -> "Etkinlik kontenjanı 1 ile 5000 arasında olmalı.";
            case "chk_etkinlik_tarih" -> "Bitiş tarihi başlangıçtan sonra olmalı.";
            case "chk_bilet_turu_fiyat" -> "Bilet fiyatı negatif olamaz.";
            case "chk_bilet_turu_kontenjan" -> "Bilet türü kontenjanı 0'dan büyük olmalı.";
            case "uq_etkinlik_bilet_turu_ad" -> "Bu etkinlikte aynı adda bir bilet türü zaten var.";
            default -> server.getMessage();
        };
    }
}
