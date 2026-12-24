package ui;

import entity.User;
import service.AnalyticsService;
import service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StatsForm extends JFrame {

    interface Report {
        List<Object[]> run() throws Exception;
    }

    private final AnalyticsService analytics;

    private final JTextField txtMinTickets = PanelHelper.textField(5);
    private final JTextField txtClubMinTickets = PanelHelper.textField(5);
    private final JTextField txtClubMinRevenue = PanelHelper.textField(7);

    public StatsForm(User user) {
        AuthService.requireAdmin(user);
        this.analytics = new AnalyticsService(user);
        setTitle("ClubHub - İstatistikler");
        UITheme.setAppIcon(this);
        setSize(1200, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI(user);
    }

    private void initUI(User user) {
        JButton btnClose = UITheme.secondaryButton("Kapat");
        btnClose.addActionListener(e -> dispose());

        txtMinTickets.setText("2");
        txtClubMinTickets.setText("2");
        txtClubMinRevenue.setText("100");

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("  Kulüp Katılımı  ", reportTab(
                PanelHelper.mutedLabel("Kulüp başına katılım ve gelir (VIEW)"), "Yenile",
                analytics::getClubStats,
                PanelHelper.readOnlyModel("Sıra", "Kulüp", "Etkinlik", "Aktif Etkinlik", "Aktif Bilet",
                        "İptal", "Gelir (TL)", "Doluluk %"),
                6, 32, 9, 12, 10, 8, 11, 10));

        tabs.addTab("  En Aktif Öğrenciler  ", reportTab(
                PanelHelper.flow(FlowLayout.LEFT,
                        PanelHelper.mutedLabel("En az aktif bilet (HAVING)"), txtMinTickets), "Listele",
                () -> analytics.getMostActiveStudents(PanelHelper.parseInt(txtMinTickets, "En az aktif bilet")),
                PanelHelper.readOnlyModel("Sıra", "Öğrenci No", "Ad Soyad", "E-posta", "Aktif Bilet",
                        "Harcama (TL)", "Ortalama (TL)"),
                6, 12, 18, 28, 10, 13, 13));

        tabs.addTab("  Öne Çıkan Kulüpler  ", reportTab(
                PanelHelper.flow(FlowLayout.LEFT,
                        PanelHelper.mutedLabel("En az bilet"), txtClubMinTickets,
                        PanelHelper.mutedLabel("ve en az gelir, TL (HAVING)"), txtClubMinRevenue), "Listele",
                () -> analytics.getTopClubs(
                        PanelHelper.parseInt(txtClubMinTickets, "En az bilet"),
                        PanelHelper.parseMoney(txtClubMinRevenue, "En az gelir")),
                PanelHelper.readOnlyModel("Kulüp", "Etkinlik", "Aktif Bilet", "Gelir (TL)", "Ortalama (TL)",
                        "En Düşük (TL)", "En Yüksek (TL)"),
                32, 9, 10, 12, 13, 13, 13));

        tabs.addTab("  Pasif Kulüpler  ", reportTab(
                PanelHelper.mutedLabel("Aktif etkinliği olmayan kulüpler (EXCEPT)"), "Yenile",
                analytics::getPassiveClubs,
                PanelHelper.readOnlyModel("ID", "Kulüp"),
                10, 90));

        tabs.addTab("  Üye ve Katılımcı  ", reportTab(
                PanelHelper.mutedLabel("Hem kulüp üyesi olan hem aktif bileti bulunan öğrenciler (INTERSECT)"), "Yenile",
                analytics::getMembersWithTickets,
                PanelHelper.readOnlyModel("ID", "Öğrenci No", "Ad Soyad"),
                10, 30, 60));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(18, 24, 20, 24));
        center.add(tabs, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        root.add(PanelHelper.topBar(user.getTamAd() + "  •  İstatistikler", btnClose), BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        add(root);
    }

    private JPanel reportTab(JComponent left, String buttonText, Report report, DefaultTableModel model, int... widths) {
        JButton button = UITheme.primaryButton(buttonText);
        button.addActionListener(e -> fill(model, report));
        fill(model, report);
        return PanelHelper.tableCard(left, button, PanelHelper.table(model, widths));
    }

    private void fill(DefaultTableModel model, Report report) {
        try {
            List<Object[]> rows = report.run();
            model.setRowCount(0);
            for (Object[] row : rows) model.addRow(row);
        } catch (Exception ex) { PanelHelper.showError(this, ex); }
    }
}
