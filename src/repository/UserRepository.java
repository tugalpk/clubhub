package repository;

import config.DatabaseConnection;
import entity.User;

import java.sql.*;

public class UserRepository {

    // [Q01] Login
    public User findByEmailAndPasswordHash(String email, String passwordHash) throws SQLException {
        String sql = "SELECT kullanici_id, ogrenci_no, ad, soyad, email, rol, kayit_tarihi " +
                "FROM kullanicilar WHERE email = lower(?) AND sifre_hash = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, passwordHash);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("kayit_tarihi");
                    return new User(
                            rs.getInt("kullanici_id"),
                            rs.getString("ogrenci_no"),
                            rs.getString("ad"),
                            rs.getString("soyad"),
                            rs.getString("email"),
                            passwordHash,
                            rs.getString("rol"),
                            ts != null ? ts.toLocalDateTime() : null
                    );
                }
            }
        }
        return null;
    }

    // [Q02] Register
    public User register(String ogrenciNo, String ad, String soyad, String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO kullanicilar (ogrenci_no, ad, soyad, email, sifre_hash, rol) " +
                "VALUES (?, ?, ?, lower(?), ?, 'user') " +
                "RETURNING kullanici_id, ogrenci_no, ad, soyad, email, rol, kayit_tarihi";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ogrenciNo);
            pstmt.setString(2, ad);
            pstmt.setString(3, soyad);
            pstmt.setString(4, email);
            pstmt.setString(5, passwordHash);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("kayit_tarihi");
                    return new User(
                            rs.getInt("kullanici_id"),
                            rs.getString("ogrenci_no"),
                            rs.getString("ad"),
                            rs.getString("soyad"),
                            rs.getString("email"),
                            passwordHash,
                            rs.getString("rol"),
                            ts != null ? ts.toLocalDateTime() : null
                    );
                }
            }
        }
        return null;
    }
}