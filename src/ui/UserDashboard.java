package ui;

import entity.TicketType;
import entity.User;
import repository.EventRepository;
import repository.TicketRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserDashboard extends JFrame {
    private final User currentUser;
    private final EventRepository eventRepo = new EventRepository();
    private final TicketRepository ticketRepo = new TicketRepository();

    private JTable tblEvents, tblTickets, tblHistory;
    private DefaultTableModel mdlEvents, mdlTickets, mdlHistory;
    private JTextField txtSearch;

    // Canlı KPI etiketleri
    private final JLabel lblActiveEventsCount = new JLabel("0");
    private final JLabel lblMyTicketsCount    = new JLabel("0");
    private final JLabel lblHistoryCount      = new JLabel("0");

    public UserDashboard(User user) {
        this.currentUser = user;
        setTitle("ClubHub - Öğrenci Paneli");
        UITheme.setAppIcon(this);
        setSize(1360, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        refreshAll();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // Üst Header Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.CARD_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
                new EmptyBorder(14, 28, 14, 28)
        ));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        brandBox.setOpaque(false);
        JLabel lblBrand = new JLabel("ClubHub");
        lblBrand.setFont(UITheme.FONT_BRAND);
        lblBrand.setForeground(UITheme.PRIMARY);

        JLabel lblUser = new JLabel(currentUser.getTamAd() + "  •  " + currentUser.getOgrenciNo());
        lblUser.setFont(UITheme.FONT_BODY);
        lblUser.setForeground(UITheme.TEXT_MUTED);

        brandBox.add(lblBrand);
        brandBox.add(lblUser);

        JButton btnLogout = UITheme.secondaryButton("Çıkış Yap");
        btnLogout.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        topBar.add(brandBox, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Merkez içerik: Üstte KPI kartları + Altta sekmeler
        JPanel centerWrap = new JPanel(new BorderLayout(0, 16));
        centerWrap.setOpaque(false);
        centerWrap.setBorder(new EmptyBorder(18, 24, 20, 24));

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(UITheme.createStatCard("AKTİF ETKİNLİK", lblActiveEventsCount, UITheme.PRIMARY));
        kpiRow.add(UITheme.createStatCard("AKTİF BİLETLERİM", lblMyTicketsCount, new Color(16, 185, 129)));
        kpiRow.add(UITheme.createStatCard("TOPLAM İŞLEM GEÇMİŞİ", lblHistoryCount, new Color(245, 158, 11)));
        centerWrap.add(kpiRow, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("  Aktif Etkinlikler  ", buildEventsTab());
        tabs.addTab("  Biletlerim  ", buildTicketsTab());
        tabs.addTab("  İşlem Geçmişim  ", buildHistoryTab());
        centerWrap.add(tabs, BorderLayout.CENTER);

        root.add(centerWrap, BorderLayout.CENTER);
        add(root);
    }

    private JPanel buildCardPanel() {
        JPanel card = UITheme.createRoundedCard(14);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        return card;
    }

    private JPanel buildEventsTab() {
        JPanel card = buildCardPanel();

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        txtSearch = new JTextField(26);
        UITheme.styleTextField(txtSearch);
        JButton btnSearch = UITheme.primaryButton("Ara");
        JButton btnReset = UITheme.secondaryButton("Tümünü Göster");

        btnSearch.addActionListener(e -> searchEvents());
        btnReset.addActionListener(e -> { txtSearch.setText(""); loadEvents(); });
        txtSearch.addActionListener(e -> searchEvents());

        left.add(txtSearch);
        left.add(btnSearch);
        left.add(btnReset);

        JButton btnBuy = UITheme.primaryButton("Bilet Satın Al");
        btnBuy.addActionListener(e -> buySelectedTicket());

        searchBar.add(left, BorderLayout.WEST);
        searchBar.add(btnBuy, BorderLayout.EAST);
        card.add(searchBar, BorderLayout.NORTH);

        mdlEvents = new DefaultTableModel(new String[]{"ID", "Etkinlik Başlığı", "Kulüp", "Yer", "Tarih", "Kalan Stok", "Min Fiyat", "Max Fiyat"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblEvents = new JTable(mdlEvents);
        UITheme.styleTable(tblEvents);
        UITheme.setColumnWidths(tblEvents, 5, 22, 22, 18, 13, 8, 6, 6);

        JScrollPane sp = new JScrollPane(tblEvents);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTicketsTab() {
        JPanel card = buildCardPanel();

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        JButton btnActive = UITheme.secondaryButton("Aktif Biletler");
        JButton btnCancelled = UITheme.secondaryButton("İptal Edilenler");
        btnActive.addActionListener(e -> loadTickets("aktif"));
        btnCancelled.addActionListener(e -> loadTickets("iptal"));
        filters.add(btnActive);
        filters.add(btnCancelled);

        JButton btnCancel = UITheme.dangerButton("Seçili Bileti İptal Et");
        btnCancel.addActionListener(e -> cancelSelectedTicket());

        top.add(filters, BorderLayout.WEST);
        top.add(btnCancel, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        mdlTickets = new DefaultTableModel(new String[]{"ID", "Bilet Kodu", "Etkinlik", "Kulüp", "Tür", "Ödenen", "Yer", "Tarih", "Durum"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTickets = new JTable(mdlTickets);
        UITheme.styleTable(tblTickets);
        UITheme.setColumnWidths(tblTickets, 5, 9, 20, 20, 9, 7, 15, 11, 6);

        JScrollPane sp = new JScrollPane(tblTickets);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildHistoryTab() {
        JPanel card = buildCardPanel();

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblInfo = new JLabel("Satın alma, giden transfer ve gelen transfer geçmişi (UNION)");
        lblInfo.setFont(UITheme.FONT_BODY);
        lblInfo.setForeground(UITheme.TEXT_MUTED);
        JButton btnRefresh = UITheme.secondaryButton("Yenile");
        btnRefresh.addActionListener(e -> loadHistory());
        top.add(lblInfo, BorderLayout.WEST);
        top.add(btnRefresh, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        mdlHistory = new DefaultTableModel(new String[]{"İşlem Türü", "Bilet Kodu", "Etkinlik", "Tarih", "Detay"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHistory = new JTable(mdlHistory);
        UITheme.styleTable(tblHistory);
        UITheme.setColumnWidths(tblHistory, 13, 9, 23, 15, 40);

        JScrollPane sp = new JScrollPane(tblHistory);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private void refreshAll() {
        loadEvents();
        loadTickets("aktif");
        loadHistory();
    }

    private void loadEvents() {
        try {
            mdlEvents.setRowCount(0);
            List<Object[]> rows = eventRepo.getActiveEventsFromView();
            for (Object[] row : rows) mdlEvents.addRow(row);
            lblActiveEventsCount.setText(String.valueOf(rows.size()));
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void searchEvents() {
        String prefix = txtSearch.getText().trim();
        if (prefix.isEmpty()) { loadEvents(); return; }
        try {
            mdlEvents.setRowCount(0);
            for (Object[] row : eventRepo.searchEventsByTitlePrefix(prefix)) mdlEvents.addRow(row);
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void loadTickets(String status) {
        try {
            mdlTickets.setRowCount(0);
            List<Object[]> rows = ticketRepo.getUserTickets(currentUser.getKullaniciId(), status);
            for (Object[] row : rows) mdlTickets.addRow(row);
            if ("aktif".equalsIgnoreCase(status)) {
                lblMyTicketsCount.setText(String.valueOf(rows.size()));
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void loadHistory() {
        try {
            mdlHistory.setRowCount(0);
            List<Object[]> rows = ticketRepo.getUserHistoryUnion(currentUser.getKullaniciId());
            for (Object[] row : rows) mdlHistory.addRow(row);
            lblHistoryCount.setText(String.valueOf(rows.size()));
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void buySelectedTicket() {
        int row = tblEvents.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen önce tablodan bir etkinlik seçin.");
            return;
        }
        int eventId = (int) mdlEvents.getValueAt(row, 0);
        try {
            List<TicketType> types = eventRepo.getTicketTypesByEvent(eventId);
            if (types.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Bu etkinlik için tanımlı bilet türü yok.");
                return;
            }
            TicketType chosen = (TicketType) JOptionPane.showInputDialog(
                    this, "Bilet türünü seçin:", "Bilet Satın Al",
                    JOptionPane.QUESTION_MESSAGE, null, types.toArray(), types.get(0)
            );
            if (chosen == null) return;

            String code = ticketRepo.purchaseTicket(chosen.getBiletTuruId(), currentUser.getKullaniciId());
            if (code != null) {
                JOptionPane.showMessageDialog(this, "Bilet satın alındı!\nBilet Kodunuz: " + code, "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                refreshAll();
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void cancelSelectedTicket() {
        int row = tblTickets.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen iptal edilecek bileti seçin.");
            return;
        }
        int ticketId = (int) mdlTickets.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Bu bileti iptal etmek istediğinize emin misiniz?", "Onay", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            if (ticketRepo.cancelTicket(ticketId, currentUser.getKullaniciId())) {
                JOptionPane.showMessageDialog(this, "Bilet iptal edildi.");
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(this, "Bilet iptal edilemedi.");
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, "Hata: " + msg, "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
    }
}