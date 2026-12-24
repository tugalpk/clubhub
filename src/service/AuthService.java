package service;

import config.DatabaseConnection;
import entity.User;
import repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

public class AuthService {
    private final UserRepository userRepository = new UserRepository();

    public User login(String email, String plainPassword) throws SQLException {
        if (email == null || email.trim().isEmpty() || plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("E-posta ve şifre boş bırakılamaz.");
        }
        String hash = sha256(plainPassword);
        DatabaseConnection.useRoleOf(null); // sifre_hash sütununu admin/user rolleri okuyamaz
        User user = userRepository.findByEmailAndPasswordHash(email.trim(), hash);
        if (user != null) {
            DatabaseConnection.useRoleOf(user.getRol());
        }
        return user;
    }

    /** Admin işlemlerinden önce çağrılır; ekranın gizli olması tek başına yeterli değildir. */
    public static void requireAdmin(User user) {
        if (user == null || !"admin".equals(user.getRol())) {
            throw new SecurityException("Bu işlem için admin yetkisi gerekiyor.");
        }
    }

    public User register(String ogrenciNo, String ad, String soyad, String email, String plainPassword) throws SQLException {
        String hash = sha256(plainPassword);
        return userRepository.register(ogrenciNo.trim(), ad.trim(), soyad.trim(), email.trim(), hash);
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 bulunamadı", e);
        }
    }
}