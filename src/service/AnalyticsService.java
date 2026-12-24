package service;

import entity.User;
import repository.AnalyticsRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/** İstatistik raporları. Öğrenci bilgisi içerdiği için yalnızca admin çalıştırabilir. */
public class AnalyticsService {
    private final User currentUser;
    private final AnalyticsRepository analyticsRepo = new AnalyticsRepository();

    public AnalyticsService(User currentUser) {
        this.currentUser = currentUser;
    }

    public List<Object[]> getClubStats() throws SQLException {
        AuthService.requireAdmin(currentUser);
        return analyticsRepo.getClubStatsFromView();
    }

    public List<Object[]> getPassiveClubs() throws SQLException {
        AuthService.requireAdmin(currentUser);
        return analyticsRepo.getPassiveClubs();
    }

    public List<Object[]> getMembersWithTickets() throws SQLException {
        AuthService.requireAdmin(currentUser);
        return analyticsRepo.getMembersWithTickets();
    }

    public List<Object[]> getMostActiveStudents(int minTickets) throws SQLException {
        AuthService.requireAdmin(currentUser);
        return analyticsRepo.getMostActiveStudents(minTickets);
    }

    public List<Object[]> getTopClubs(int minTickets, BigDecimal minRevenue) throws SQLException {
        AuthService.requireAdmin(currentUser);
        return analyticsRepo.getTopClubs(minTickets, minRevenue);
    }
}
