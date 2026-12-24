package ui;

import entity.Club;
import entity.Event;
import entity.User;
import service.AuthService;
import service.EventService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboard extends JFrame {
    private final User currentUser;
    private final EventService eventService;
    private StatsForm statsForm;

    // Tablo satırlarının karşılığı; satır numarası listedeki sırayla aynıdır
    private List<Event> events = new ArrayList<>();
    private List<Club> clubs = new ArrayList<>();

    private final DefaultTableModel mdlEvents = PanelHelper.readOnlyModel(
            "ID", "Etkinlik Başlığı", "Kulüp", "Yer", "Başlangıç", "Bitiş", "Kontenjan", "Durum");
    private final DefaultTableModel mdlClubs = PanelHelper.readOnlyModel(
            "ID", "Kulüp", "Açıklama", "Kuruluş");
    private final DefaultTableModel mdlHistory = PanelHelper.readOnlyModel(
            "Öğrenci", "Bilet Kodu", "Etkinlik", "Tür", "Ödenen", "Satın Alma", "Durum");

    private final JTable tblEvents = PanelHelper.table(mdlEvents, 5, 24, 22, 18, 12, 12, 8, 9);
    private final JTable tblClubs = PanelHelper.table(mdlClubs, 5, 28, 55, 12);
    private final JTable tblHistory = PanelHelper.table(mdlHistory, 15, 10, 28, 14, 8, 14, 8);

    private final JTextField txtSearch = PanelHelper.textField(24);
    private final JTextField txtStudentNo = PanelHelper.textField(16);

    private final JLabel lblEventCount = new JLabel("0");
    private final JLabel lblActiveEventCount = new JLabel("0");
    private final JLabel lblClubCount = new JLabel("0");

    public AdminDashboard(User user) {
        AuthService.requireAdmin(user);
        this.currentUser = user;
        this.eventService = new EventService(user);
        setTitle("ClubHub - Yönetim Paneli");
        UITheme.setAppIcon(this);
        setSize(1360, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        loadAll();
    }

    private void initUI() {
        JButton btnStats = UITheme.primaryButton("İstatistikler");
        btnStats.addActionListener(e -> openStats());
        JButton btnLogout = UITheme.secondaryButton("Çıkış Yap");
        btnLogout.addActionListener(e -> logout());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        root.add(PanelHelper.topBar(currentUser.getTamAd() + "  •  Admin", btnStats, btnLogout), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(18, 24, 20, 24));

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(UITheme.createStatCard("TOPLAM ETKİNLİK", lblEventCount, UITheme.PRIMARY));
        kpiRow.add(UITheme.createStatCard("AKTİF ETKİNLİK", lblActiveEventCount, new Color(16, 185, 129)));
        kpiRow.add(UITheme.createStatCard("KULÜP", lblClubCount, new Color(245, 158, 11)));
        center.add(kpiRow, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("  Etkinlikler  ", buildEventsTab());
        tabs.addTab("  Kulüpler  ", buildClubsTab());
        tabs.addTab("  Öğrenci Bilet Geçmişi  ", buildHistoryTab());
        center.add(tabs, BorderLayout.CENTER);

        root.add(center, BorderLayout.CENTER);
        add(root);
    }

    private JPanel buildEventsTab() {
        JButton btnSearch = UITheme.secondaryButton("Ara");
        JButton btnReset = UITheme.secondaryButton("Tümünü Göster");
        btnSearch.addActionListener(e -> loadEvents());
        txtSearch.addActionListener(e -> loadEvents());
        btnReset.addActionListener(e -> { txtSearch.setText(""); loadEvents(); });

        JButton btnAdd = UITheme.primaryButton("Etkinlik Ekle");
        JButton btnEdit = UITheme.secondaryButton("Güncelle");
        JButton btnTicketType = UITheme.secondaryButton("Bilet Türü Ekle");
        JButton btnDelete = UITheme.dangerButton("Sil");
        btnAdd.addActionListener(e -> openEventForm(null));
        btnEdit.addActionListener(e -> {
            Event event = selectedEvent();
            if (event != null) openEventForm(event);
        });
        btnTicketType.addActionListener(e -> openTicketTypeForm());
        btnDelete.addActionListener(e -> deleteSelectedEvent());

        return PanelHelper.tableCard(
                PanelHelper.flow(FlowLayout.LEFT, txtSearch, btnSearch, btnReset),
                PanelHelper.flow(FlowLayout.RIGHT, btnAdd, btnEdit, btnTicketType, btnDelete),
                tblEvents);
    }

    private JPanel buildClubsTab() {
        JButton btnDelete = UITheme.dangerButton("Seçili Kulübü Sil");
        btnDelete.addActionListener(e -> deleteSelectedClub());
        return PanelHelper.tableCard(
                PanelHelper.mutedLabel("Etkinliği olan kulüp silinemez (ON DELETE RESTRICT)"),
                btnDelete, tblClubs);
    }

    private JPanel buildHistoryTab() {
        JButton btnSearch = UITheme.primaryButton("Ara");
        btnSearch.addActionListener(e -> searchHistory());
        txtStudentNo.addActionListener(e -> searchHistory());
        return PanelHelper.tableCard(
                PanelHelper.flow(FlowLayout.LEFT, PanelHelper.mutedLabel("Öğrenci no"), txtStudentNo, btnSearch),
                new JLabel(), tblHistory);
    }

    // ---- Listeleme ----

    private void loadAll() {
        loadClubs();
        loadEvents();
    }

    private void loadClubs() {
        try {
            clubs = eventService.getClubs();
            mdlClubs.setRowCount(0);
            DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            for (Club c : clubs) {
                mdlClubs.addRow(new Object[]{c.getKulupId(), c.getAd(), c.getAciklama(),
                        c.getKurulusTarihi() == null ? "" : c.getKurulusTarihi().format(format)});
            }
            lblClubCount.setText(String.valueOf(clubs.size()));
        } catch (Exception ex) { PanelHelper.showError(this, ex); }
    }

    private void loadEvents() {
        try {
            String prefix = txtSearch.getText().trim();
            events = eventService.findEvents(prefix);

            Map<Integer, String> clubNames = new HashMap<>();
            for (Club c : clubs) clubNames.put(c.getKulupId(), c.getAd());

            mdlEvents.setRowCount(0);
            for (Event ev : events) {
                mdlEvents.addRow(new Object[]{ev.getEtkinlikId(), ev.getBaslik(), clubNames.get(ev.getKulupId()),
                        ev.getYer(), PanelHelper.formatDate(ev.getBaslangicTarihi()),
                        PanelHelper.formatDate(ev.getBitisTarihi()), ev.getToplamKontenjan(), ev.getDurum()});
            }
            // Üstteki sayılar arama sonucunu değil, tüm etkinlikleri gösterir
            if (prefix.isEmpty()) {
                lblEventCount.setText(String.valueOf(events.size()));
                lblActiveEventCount.setText(String.valueOf(
                        events.stream().filter(ev -> "aktif".equals(ev.getDurum())).count()));
            }
        } catch (Exception ex) { PanelHelper.showError(this, ex); }
    }

    private void searchHistory() {
        try {
            String studentNo = PanelHelper.requireText(txtStudentNo, "Öğrenci no");
            mdlHistory.setRowCount(0);
            for (Object[] row : eventService.getTicketHistory(studentNo)) {
                row[5] = PanelHelper.formatDate((LocalDateTime) row[5]);
                mdlHistory.addRow(row);
            }
            if (mdlHistory.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, studentNo + " numarasına ait bilet bulunamadı.");
            }
        } catch (Exception ex) { PanelHelper.showError(this, ex); }
    }

    // ---- Etkinlik işlemleri ----

    /** event null ise yeni kayıt, değilse güncelleme formu açar. */
    private void openEventForm(Event event) {
        boolean isNew = event == null;

        JComboBox<Club> cmbClub = new JComboBox<>(clubs.toArray(new Club[0]));
        JTextField txtTitle = PanelHelper.textField(30);
        JTextField txtDescription = PanelHelper.textField(30);
        JTextField txtPlace = PanelHelper.textField(30);
        JTextField txtStart = PanelHelper.textField(30);
        JTextField txtEnd = PanelHelper.textField(30);
        JTextField txtQuota = PanelHelper.textField(30);
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"aktif", "iptal", "tamamlandi"});

        if (!isNew) {
            txtTitle.setText(event.getBaslik());
            txtDescription.setText(event.getAciklama());
            txtPlace.setText(event.getYer());
            txtStart.setText(PanelHelper.formatDate(event.getBaslangicTarihi()));
            txtEnd.setText(PanelHelper.formatDate(event.getBitisTarihi()));
            txtQuota.setText(String.valueOf(event.getToplamKontenjan()));
            cmbStatus.setSelectedItem(event.getDurum());
        }

        FormDialog dialog = new FormDialog(this, isNew ? "Etkinlik Ekle" : "Etkinliği Güncelle", () -> {
            Event form = new Event(
                    isNew ? 0 : event.getEtkinlikId(),
                    isNew ? selectedClubId(cmbClub) : event.getKulupId(),
                    PanelHelper.requireText(txtTitle, "Başlık"),
                    txtDescription.getText().trim(),
                    PanelHelper.requireText(txtPlace, "Yer"),
                    PanelHelper.parseDate(txtStart, "Başlangıç"),
                    PanelHelper.parseDate(txtEnd, "Bitiş"),
                    PanelHelper.parseInt(txtQuota, "Kontenjan"),
                    isNew ? "aktif" : (String) cmbStatus.getSelectedItem());
            if (isNew) {
                int newId = eventService.addEvent(form);
                JOptionPane.showMessageDialog(this, "Etkinlik eklendi.\nSequence'in atadığı etkinlik no: " + newId
                        + "\nSatışa açmak için bilet türü ekleyin.");
            } else {
                eventService.updateEvent(form);
            }
            txtSearch.setText("");
            loadEvents();
        });
        if (isNew) dialog.addRow("Kulüp", cmbClub);
        dialog.addRow("Başlık", txtTitle);
        dialog.addRow("Açıklama", txtDescription);
        dialog.addRow("Yer", txtPlace);
        dialog.addRow("Başlangıç (gg.aa.yyyy ss:dd)", txtStart);
        dialog.addRow("Bitiş (gg.aa.yyyy ss:dd)", txtEnd);
        dialog.addRow("Kontenjan", txtQuota);
        if (!isNew) dialog.addRow("Durum", cmbStatus);
        dialog.open();
    }

    private int selectedClubId(JComboBox<Club> cmbClub) {
        Club club = (Club) cmbClub.getSelectedItem();
        if (club == null) throw new IllegalArgumentException("Önce bir kulüp olmalı.");
        return club.getKulupId();
    }

    private void openTicketTypeForm() {
        Event event = selectedEvent();
        if (event == null) return;

        JTextField txtName = PanelHelper.textField(24);
        JTextField txtPrice = PanelHelper.textField(24);
        JTextField txtQuota = PanelHelper.textField(24);

        FormDialog dialog = new FormDialog(this, "Bilet Türü Ekle: " + event.getBaslik(), () -> {
            String name = PanelHelper.requireText(txtName, "Ad");
            BigDecimal price = PanelHelper.parseMoney(txtPrice, "Fiyat");
            int quota = PanelHelper.parseInt(txtQuota, "Kontenjan");
            eventService.addTicketType(event.getEtkinlikId(), name, price, quota);
            JOptionPane.showMessageDialog(this, "\"" + name + "\" bilet türü eklendi.");
        });
        dialog.addRow("Ad", txtName);
        dialog.addRow("Fiyat (TL)", txtPrice);
        dialog.addRow("Kontenjan", txtQuota);
        dialog.open();
    }

    private void deleteSelectedEvent() {
        Event event = selectedEvent();
        if (event == null || !confirm("\"" + event.getBaslik() + "\" etkinliği silinsin mi?")) return;
        try {
            eventService.deleteEvent(event.getEtkinlikId());
            loadEvents();
            JOptionPane.showMessageDialog(this, "Etkinlik silindi.");
        } catch (Exception ex) { PanelHelper.showError(this, ex); }
    }

    // ---- Kulüp işlemleri ----

    private void deleteSelectedClub() {
        int row = tblClubs.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen önce tablodan bir kulüp seçin.");
            return;
        }
        Club club = clubs.get(row);
        if (!confirm("\"" + club.getAd() + "\" ve üyelik kayıtları silinsin mi?")) return;
        try {
            eventService.deleteClub(club.getKulupId());
            loadAll();
            JOptionPane.showMessageDialog(this, "Kulüp silindi.");
        } catch (Exception ex) { PanelHelper.showError(this, ex); }
    }

    // ---- Yardımcılar ----

    private Event selectedEvent() {
        int row = tblEvents.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen önce tablodan bir etkinlik seçin.");
            return null;
        }
        return events.get(row);
    }

    private boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Onay", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void openStats() {
        if (statsForm == null || !statsForm.isDisplayable()) {
            statsForm = new StatsForm(currentUser);
        }
        statsForm.setVisible(true);
        statsForm.toFront();
    }

    private void logout() {
        if (statsForm != null) statsForm.dispose();
        new LoginForm().setVisible(true);
        dispose();
    }
}
