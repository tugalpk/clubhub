package repository;

import config.DatabaseConnection;
import config.NoticeHelper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TicketRepository {

    // [Q08] Bilet Satın Al (seq_bilet_id ve seq_bilet_kodu otomatik atanır)
    public String purchaseTicket(int ticketTypeId, int userId) throws SQLException {
        String sql = "INSERT INTO biletler (bilet_turu_id, kullanici_id, odenen_tutar) " +
                "SELECT bt.bilet_turu_id, ?, bt.fiyat " +
                "FROM bilet_turleri bt JOIN etkinlikler e ON e.etkinlik_id = bt.etkinlik_id " +
                "WHERE bt.bilet_turu_id = ? AND e.durum = 'aktif' " +
                "RETURNING bilet_kodu";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, ticketTypeId);

            try (ResultSet rs = pstmt.executeQuery()) {
                NoticeHelper.showWarnings(pstmt); // Trigger mesajı varsa popup gösterir
                if (rs.next()) {
                    return rs.getString("bilet_kodu");
                }
            }
        }
        return null;
    }

    // [Q09] Bilet İptal Et
    public boolean cancelTicket(int ticketId, int userId) throws SQLException {
        String sql = "UPDATE biletler SET durum = 'iptal' " +
                "WHERE bilet_id = ? AND kullanici_id = ? AND durum = 'aktif'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, ticketId);
            pstmt.setInt(2, userId);
            int affected = pstmt.executeUpdate();
            NoticeHelper.showWarnings(pstmt);
            return affected > 0;
        }
    }

    // [Q10] Kullanıcının biletlerini listele
    public List<Object[]> getUserTickets(int userId, String status) throws SQLException {
        String sql = "SELECT b.bilet_id, b.bilet_kodu, e.baslik, k.ad AS kulup_adi, bt.ad AS bilet_turu, " +
                "b.odenen_tutar, e.yer, e.baslangic_tarihi, b.durum " +
                "FROM biletler b " +
                "JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id " +
                "JOIN etkinlikler e ON e.etkinlik_id = bt.etkinlik_id " +
                "JOIN kulupler k ON k.kulup_id = e.kulup_id " +
                "WHERE b.kullanici_id = ? AND b.durum = ? " +
                "ORDER BY e.baslangic_tarihi ASC";

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getInt("bilet_id"),
                            rs.getString("bilet_kodu"),
                            rs.getString("baslik"),
                            rs.getString("kulup_adi"),
                            rs.getString("bilet_turu"),
                            rs.getBigDecimal("odenen_tutar"),
                            rs.getString("yer"),
                            rs.getTimestamp("baslangic_tarihi"),
                            rs.getString("durum")
                    });
                }
            }
        }
        return rows;
    }

    // [Q19] UNION: Satın Alma + Giden Transfer + Gelen Transfer geçmişi
    public List<Object[]> getUserHistoryUnion(int userId) throws SQLException {
        String sql =
                "SELECT 'SATIN ALMA'::VARCHAR AS islem_turu, b.bilet_kodu, e.baslik AS etkinlik_baslik, " +
                        "b.satin_alma_tarihi AS islem_tarihi, ('Bilet türü: ' || bt.ad || ' (' || b.durum || ')')::TEXT AS detay " +
                        "FROM biletler b JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id " +
                        "JOIN etkinlikler e ON e.etkinlik_id = bt.etkinlik_id " +
                        "WHERE b.kullanici_id = ? AND NOT EXISTS ( " +
                        "    SELECT 1 FROM bilet_transferleri tr WHERE tr.bilet_id = b.bilet_id AND tr.yeni_kullanici_id = b.kullanici_id " +
                        ") " +
                        "UNION " +
                        "SELECT 'TRANSFER (GİDEN)'::VARCHAR AS islem_turu, b.bilet_kodu, e.baslik AS etkinlik_baslik, " +
                        "tr.transfer_tarihi AS islem_tarihi, ('Alıcı: ' || yeni.ad || ' ' || yeni.soyad || COALESCE(' - ' || tr.aciklama, ''))::TEXT AS detay " +
                        "FROM bilet_transferleri tr JOIN biletler b ON b.bilet_id = tr.bilet_id " +
                        "JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id " +
                        "JOIN etkinlikler e ON e.etkinlik_id = bt.etkinlik_id " +
                        "JOIN kullanicilar yeni ON yeni.kullanici_id = tr.yeni_kullanici_id " +
                        "WHERE tr.onceki_kullanici_id = ? " +
                        "UNION " +
                        "SELECT 'TRANSFER (GELEN)'::VARCHAR AS islem_turu, b.bilet_kodu, e.baslik AS etkinlik_baslik, " +
                        "tr.transfer_tarihi AS islem_tarihi, ('Gönderen: ' || eski.ad || ' ' || eski.soyad || COALESCE(' - ' || tr.aciklama, ''))::TEXT AS detay " +
                        "FROM bilet_transferleri tr JOIN biletler b ON b.bilet_id = tr.bilet_id " +
                        "JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id " +
                        "JOIN etkinlikler e ON e.etkinlik_id = bt.etkinlik_id " +
                        "JOIN kullanicilar eski ON eski.kullanici_id = tr.onceki_kullanici_id " +
                        "WHERE tr.yeni_kullanici_id = ? " +
                        "ORDER BY islem_tarihi DESC";

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getString("islem_turu"),
                            rs.getString("bilet_kodu"),
                            rs.getString("etkinlik_baslik"),
                            rs.getTimestamp("islem_tarihi"),
                            rs.getString("detay")
                    });
                }
            }
        }
        return rows;
    }

    // [Q16] Öğrenci numarasına göre bilet geçmişi (admin)
    public List<Object[]> getTicketHistoryByStudentNo(String studentNo) throws SQLException {
        String sql = "SELECT u.ad || ' ' || u.soyad AS ogrenci_ad_soyad, b.bilet_kodu, " +
                "e.baslik AS etkinlik_baslik, bt.ad AS bilet_turu, b.odenen_tutar, b.satin_alma_tarihi, b.durum " +
                "FROM kullanicilar u " +
                "JOIN biletler b ON b.kullanici_id = u.kullanici_id " +
                "JOIN bilet_turleri bt ON bt.bilet_turu_id = b.bilet_turu_id " +
                "JOIN etkinlikler e ON e.etkinlik_id = bt.etkinlik_id " +
                "WHERE u.ogrenci_no = ? ORDER BY b.satin_alma_tarihi DESC";

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentNo);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getString("ogrenci_ad_soyad"),
                            rs.getString("bilet_kodu"),
                            rs.getString("etkinlik_baslik"),
                            rs.getString("bilet_turu"),
                            rs.getBigDecimal("odenen_tutar"),
                            rs.getObject("satin_alma_tarihi", LocalDateTime.class),
                            rs.getString("durum")
                    });
                }
            }
        }
        return rows;
    }
}
