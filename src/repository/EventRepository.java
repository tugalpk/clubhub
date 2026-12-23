package repository;

import config.DatabaseConnection;
import entity.TicketType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventRepository {

    // [Q11] vw_active_events VIEW'ından tüm aktif etkinlikleri getirir
    public List<Object[]> getActiveEventsFromView() throws SQLException {
        String sql = "SELECT etkinlik_id, baslik, kulup_adi, yer, baslangic_tarihi, " +
                "toplam_kalan_stok, en_dusuk_fiyat, en_yuksek_fiyat " +
                "FROM vw_active_events ORDER BY baslangic_tarihi ASC";

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getInt("etkinlik_id"),
                        rs.getString("baslik"),
                        rs.getString("kulup_adi"),
                        rs.getString("yer"),
                        rs.getTimestamp("baslangic_tarihi"),
                        rs.getInt("toplam_kalan_stok"),
                        rs.getBigDecimal("en_dusuk_fiyat"),
                        rs.getBigDecimal("en_yuksek_fiyat")
                });
            }
        }
        return rows;
    }

    // [Q13] INDEX (idx_etkinlikler_baslik_lower) üzerinden başlık önek araması
    public List<Object[]> searchEventsByTitlePrefix(String prefix) throws SQLException {
        String sql = "SELECT e.etkinlik_id, e.baslik, k.ad AS kulup_adi, e.yer, " +
                "e.baslangic_tarihi, e.toplam_kontenjan, e.durum " +
                "FROM etkinlikler e JOIN kulupler k ON k.kulup_id = e.kulup_id " +
                "WHERE lower(e.baslik) LIKE lower(?) || '%' " +
                "ORDER BY e.baslangic_tarihi ASC";

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, prefix);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getInt("etkinlik_id"),
                            rs.getString("baslik"),
                            rs.getString("kulup_adi"),
                            rs.getString("yer"),
                            rs.getTimestamp("baslangic_tarihi"),
                            rs.getInt("toplam_kontenjan"),
                            rs.getString("durum"),
                            "-"
                    });
                }
            }
        }
        return rows;
    }

    // [Q10c] Seçilen etkinliğin bilet türlerini getirir
    public List<TicketType> getTicketTypesByEvent(int eventId) throws SQLException {
        String sql = "SELECT bilet_turu_id, etkinlik_id, ad, fiyat, kontenjan, kalan_stok " +
                "FROM bilet_turleri WHERE etkinlik_id = ? ORDER BY fiyat ASC";

        List<TicketType> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new TicketType(
                            rs.getInt("bilet_turu_id"),
                            rs.getInt("etkinlik_id"),
                            rs.getString("ad"),
                            rs.getBigDecimal("fiyat"),
                            rs.getInt("kontenjan"),
                            rs.getInt("kalan_stok")
                    ));
                }
            }
        }
        return list;
    }
}