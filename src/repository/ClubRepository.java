package repository;

import config.DatabaseConnection;
import entity.Club;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClubRepository {

    // [Q10b] Kulüp listesi (admin tablosu ve etkinlik formundaki seçim kutusu)
    public List<Club> getClubs() throws SQLException {
        String sql = "SELECT kulup_id, ad, aciklama, kurulus_tarihi, yonetici_id FROM kulupler ORDER BY ad ASC";

        List<Club> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Club(
                        rs.getInt("kulup_id"),
                        rs.getString("ad"),
                        rs.getString("aciklama"),
                        rs.getObject("kurulus_tarihi", LocalDate.class),
                        rs.getInt("yonetici_id")
                ));
            }
        }
        return list;
    }

    // [Q07] Kulüp sil: etkinliği varsa ON DELETE RESTRICT reddeder
    public boolean deleteClub(int clubId) throws SQLException {
        String sql = "DELETE FROM kulupler WHERE kulup_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, clubId);
            return pstmt.executeUpdate() > 0;
        }
    }
}
