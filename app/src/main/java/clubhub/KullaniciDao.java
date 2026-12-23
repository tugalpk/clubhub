package clubhub;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.Optional;

public final class KullaniciDao {

    // sql/05_queries.sql [Q01]
    private static final String GIRIS = """
            SELECT kullanici_id, ogrenci_no, ad, soyad, email, rol
            FROM kullanicilar
            WHERE email = lower(?)
              AND sifre_hash = ?
            """;

    private KullaniciDao() {
    }

    /** E-posta ve şifre eşleşirse kullanıcıyı, eşleşmezse boş sonuç döndürür. */
    public static Optional<Kullanici> girisYap(String email, String sifre) throws SQLException {
        try (Connection con = Db.baglan();
             PreparedStatement ps = con.prepareStatement(GIRIS)) {
            ps.setString(1, email);
            ps.setString(2, sha256(sifre));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Kullanici(
                        rs.getInt("kullanici_id"),
                        rs.getString("ogrenci_no"),
                        rs.getString("ad"),
                        rs.getString("soyad"),
                        rs.getString("email"),
                        Rol.coz(rs.getString("rol"))));
            }
        }
    }

    private static String sha256(String metin) {
        try {
            byte[] ozet = MessageDigest.getInstance("SHA-256").digest(metin.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(ozet);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
