package repository;

import config.DatabaseConnection;
import entity.Event;
import entity.TicketType;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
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

    // Admin tablosu: durumundan bağımsız tüm etkinlikler; önek boşsa hepsi gelir
    public List<Event> findEvents(String titlePrefix) throws SQLException {
        String sql = "SELECT etkinlik_id, kulup_id, baslik, aciklama, yer, baslangic_tarihi, " +
                "bitis_tarihi, toplam_kontenjan, durum FROM etkinlikler " +
                "WHERE lower(baslik) LIKE lower(?) || '%' ORDER BY baslangic_tarihi DESC";

        List<Event> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, titlePrefix);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Event(
                            rs.getInt("etkinlik_id"),
                            rs.getInt("kulup_id"),
                            rs.getString("baslik"),
                            rs.getString("aciklama"),
                            rs.getString("yer"),
                            rs.getObject("baslangic_tarihi", LocalDateTime.class),
                            rs.getObject("bitis_tarihi", LocalDateTime.class),
                            rs.getInt("toplam_kontenjan"),
                            rs.getString("durum")
                    ));
                }
            }
        }
        return list;
    }

    // [Q03] Etkinlik ekle: etkinlik_id verilmez, seq_etkinlik_id otomatik atar
    public int insertEvent(Event event) throws SQLException {
        String sql = "INSERT INTO etkinlikler (kulup_id, baslik, aciklama, yer, baslangic_tarihi, " +
                "bitis_tarihi, toplam_kontenjan, durum) VALUES (?, ?, ?, ?, ?, ?, ?, 'aktif') " +
                "RETURNING etkinlik_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, event.getKulupId());
            pstmt.setString(2, event.getBaslik());
            pstmt.setString(3, event.getAciklama());
            pstmt.setString(4, event.getYer());
            pstmt.setObject(5, event.getBaslangicTarihi());
            pstmt.setObject(6, event.getBitisTarihi());
            pstmt.setInt(7, event.getToplamKontenjan());
            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt("etkinlik_id");
            }
        }
    }

    // [Q05] Etkinlik güncelle
    public boolean updateEvent(Event event) throws SQLException {
        String sql = "UPDATE etkinlikler SET baslik = ?, aciklama = ?, yer = ?, baslangic_tarihi = ?, " +
                "bitis_tarihi = ?, toplam_kontenjan = ?, durum = ? WHERE etkinlik_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, event.getBaslik());
            pstmt.setString(2, event.getAciklama());
            pstmt.setString(3, event.getYer());
            pstmt.setObject(4, event.getBaslangicTarihi());
            pstmt.setObject(5, event.getBitisTarihi());
            pstmt.setInt(6, event.getToplamKontenjan());
            pstmt.setString(7, event.getDurum());
            pstmt.setInt(8, event.getEtkinlikId());
            return pstmt.executeUpdate() > 0;
        }
    }

    // [Q06] Etkinlik sil: bilet kaydı varsa ON DELETE RESTRICT reddeder
    public boolean deleteEvent(int eventId) throws SQLException {
        String sql = "DELETE FROM etkinlikler WHERE etkinlik_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // [Q04] Bilet türü ekle: başlangıçta kalan_stok = kontenjan
    public void insertTicketType(int eventId, String name, BigDecimal price, int quota) throws SQLException {
        String sql = "INSERT INTO bilet_turleri (etkinlik_id, ad, fiyat, kontenjan, kalan_stok) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            pstmt.setString(2, name);
            pstmt.setBigDecimal(3, price);
            pstmt.setInt(4, quota);
            pstmt.setInt(5, quota);
            pstmt.executeUpdate();
        }
    }

    // Kontenjan, satılmış aktif bilet sayısının altına indirilmesin diye kullanılır
    public int countActiveTickets(int eventId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM biletler b " +
                "JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id " +
                "WHERE bt.etkinlik_id = ? AND b.durum = 'aktif'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
