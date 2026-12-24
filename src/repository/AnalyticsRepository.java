package repository;

import config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsRepository {

    // [Q12] VIEW: kulüp başına katılım ve gelir
    public List<Object[]> getClubStatsFromView() throws SQLException {
        return query("SELECT katilim_sirasi, kulup_adi, toplam_etkinlik_sayisi, aktif_etkinlik_sayisi, " +
                "aktif_katilim_sayisi, iptal_bilet_sayisi, toplam_gelir, doluluk_orani_yuzde " +
                "FROM vw_kulup_katilim_istatistikleri ORDER BY katilim_sirasi ASC, kulup_adi ASC");
    }

    // [Q18] EXCEPT: aktif etkinliği olmayan kulüpler
    public List<Object[]> getPassiveClubs() throws SQLException {
        return query("SELECT kulup_id, ad AS kulup_adi FROM kulupler " +
                "EXCEPT " +
                "SELECT k.kulup_id, k.ad AS kulup_adi FROM kulupler k " +
                "JOIN etkinlikler e ON e.kulup_id = k.kulup_id WHERE e.durum = 'aktif' " +
                "ORDER BY kulup_id ASC");
    }

    // [Q20] INTERSECT: hem kulüp üyesi olan hem de aktif bileti bulunan öğrenciler
    public List<Object[]> getMembersWithTickets() throws SQLException {
        return query("SELECT u.kullanici_id, u.ogrenci_no, u.ad || ' ' || u.soyad AS ad_soyad " +
                "FROM kullanicilar u JOIN kulup_uyelikleri ku ON ku.kullanici_id = u.kullanici_id " +
                "WHERE u.rol = 'user' " +
                "INTERSECT " +
                "SELECT u.kullanici_id, u.ogrenci_no, u.ad || ' ' || u.soyad AS ad_soyad " +
                "FROM kullanicilar u JOIN biletler b ON b.kullanici_id = u.kullanici_id " +
                "WHERE u.rol = 'user' AND b.durum = 'aktif' " +
                "ORDER BY kullanici_id ASC");
    }

    // [Q21] GROUP BY + HAVING: en az minTickets aktif bileti olan öğrenciler
    public List<Object[]> getMostActiveStudents(int minTickets) throws SQLException {
        return query("SELECT DENSE_RANK() OVER (ORDER BY COUNT(b.bilet_id) DESC, SUM(b.odenen_tutar) DESC) AS aktiflik_sirasi, " +
                "u.ogrenci_no, u.ad || ' ' || u.soyad AS ad_soyad, u.email, " +
                "COUNT(b.bilet_id) AS aktif_bilet_sayisi, SUM(b.odenen_tutar) AS toplam_harcama, " +
                "ROUND(AVG(b.odenen_tutar), 2) AS ortalama_bilet_tutari " +
                "FROM kullanicilar u JOIN biletler b ON b.kullanici_id = u.kullanici_id " +
                "WHERE u.rol = 'user' AND b.durum = 'aktif' " +
                "GROUP BY u.kullanici_id, u.ogrenci_no, u.ad, u.soyad, u.email " +
                "HAVING COUNT(b.bilet_id) >= ? " +
                "ORDER BY aktif_bilet_sayisi DESC, toplam_harcama DESC", minTickets);
    }

    // [Q22] GROUP BY + HAVING: bilet sayısı ve geliri verilen eşiklerin üstünde olan kulüpler
    public List<Object[]> getTopClubs(int minTickets, BigDecimal minRevenue) throws SQLException {
        return query("SELECT k.ad AS kulup_adi, COUNT(DISTINCT e.etkinlik_id) AS etkinlik_sayisi, " +
                "COUNT(b.bilet_id) AS satilan_aktif_bilet, SUM(b.odenen_tutar) AS toplam_gelir, " +
                "ROUND(AVG(b.odenen_tutar), 2) AS ortalama_bilet_geliri, " +
                "MIN(b.odenen_tutar) AS en_dusuk_odeme, MAX(b.odenen_tutar) AS en_yuksek_odeme " +
                "FROM kulupler k JOIN etkinlikler e ON e.kulup_id = k.kulup_id " +
                "JOIN bilet_turleri bt ON bt.etkinlik_id = e.etkinlik_id " +
                "JOIN biletler b ON b.bilet_turu_id = bt.bilet_turu_id " +
                "WHERE b.durum = 'aktif' GROUP BY k.kulup_id, k.ad " +
                "HAVING COUNT(b.bilet_id) >= ? AND SUM(b.odenen_tutar) >= ? " +
                "ORDER BY satilan_aktif_bilet DESC, toplam_gelir DESC", minTickets, minRevenue);
    }

    // Raporlar yalnızca tabloda gösterildiği için satırlar SELECT'teki sütun sırasıyla döner
    private List<Object[]> query(String sql, Object... params) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                int columnCount = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Object[] row = new Object[columnCount];
                    for (int i = 0; i < columnCount; i++) {
                        row[i] = rs.getObject(i + 1);
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }
}
