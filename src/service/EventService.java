package service;

import entity.Club;
import entity.Event;
import entity.User;
import repository.ClubRepository;
import repository.EventRepository;
import repository.TicketRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/** Yönetim panelinin işlemleri. Her işlemden önce admin yetkisi kontrol edilir. */
public class EventService {
    private final User currentUser;
    private final EventRepository eventRepo = new EventRepository();
    private final ClubRepository clubRepo = new ClubRepository();
    private final TicketRepository ticketRepo = new TicketRepository();

    public EventService(User currentUser) {
        this.currentUser = currentUser;
    }

    public List<Event> findEvents(String titlePrefix) throws SQLException {
        AuthService.requireAdmin(currentUser);
        return eventRepo.findEvents(titlePrefix);
    }

    /** Sequence'in atadığı etkinlik numarasını döndürür. */
    public int addEvent(Event event) throws SQLException {
        AuthService.requireAdmin(currentUser);
        return eventRepo.insertEvent(event);
    }

    public void updateEvent(Event event) throws SQLException {
        AuthService.requireAdmin(currentUser);
        int sold = eventRepo.countActiveTickets(event.getEtkinlikId());
        if (event.getToplamKontenjan() < sold) {
            throw new IllegalArgumentException("Kontenjan, satılmış " + sold + " aktif biletin altına indirilemez.");
        }
        requireFound(eventRepo.updateEvent(event));
    }

    public void deleteEvent(int eventId) throws SQLException {
        AuthService.requireAdmin(currentUser);
        requireFound(eventRepo.deleteEvent(eventId));
    }

    public void addTicketType(int eventId, String name, BigDecimal price, int quota) throws SQLException {
        AuthService.requireAdmin(currentUser);
        eventRepo.insertTicketType(eventId, name, price, quota);
    }

    public List<Club> getClubs() throws SQLException {
        AuthService.requireAdmin(currentUser);
        return clubRepo.getClubs();
    }

    public void deleteClub(int clubId) throws SQLException {
        AuthService.requireAdmin(currentUser);
        requireFound(clubRepo.deleteClub(clubId));
    }

    public List<Object[]> getTicketHistory(String studentNo) throws SQLException {
        AuthService.requireAdmin(currentUser);
        return ticketRepo.getTicketHistoryByStudentNo(studentNo);
    }

    private void requireFound(boolean found) {
        if (!found) {
            throw new IllegalStateException("Kayıt bulunamadı, başka biri silmiş olabilir. Listeyi yenileyin.");
        }
    }
}
