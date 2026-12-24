package ui;

import config.SqlErrorHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** AdminDashboard ve StatsForm'un ortak parçaları. Renk ve yazı tipleri UITheme'den gelir. */
class PanelHelper {
    // STRICT: 31.02.2027 gibi olmayan tarihler kabul edilmez
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    static JPanel topBar(String subtitle, JButton... buttons) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.CARD_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
                new EmptyBorder(14, 28, 14, 28)
        ));

        JLabel lblBrand = new JLabel("ClubHub");
        lblBrand.setFont(UITheme.FONT_BRAND);
        lblBrand.setForeground(UITheme.PRIMARY);
        bar.add(flow(FlowLayout.LEFT, lblBrand, mutedLabel(subtitle)), BorderLayout.WEST);
        bar.add(flow(FlowLayout.RIGHT, buttons), BorderLayout.EAST);
        return bar;
    }

    static JPanel flow(int align, JComponent... components) {
        JPanel panel = new JPanel(new FlowLayout(align, 8, 0));
        panel.setOpaque(false);
        for (JComponent c : components) panel.add(c);
        return panel;
    }

    static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_BODY);
        label.setForeground(UITheme.TEXT_MUTED);
        return label;
    }

    static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        UITheme.styleTextField(field);
        return field;
    }

    static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    static JTable table(DefaultTableModel model, int... widths) {
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        UITheme.setColumnWidths(table, widths);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return table;
    }

    /** Üstte araç çubuğu, altta tablo olan beyaz kart. */
    static JPanel tableCard(JComponent left, JComponent right, JTable table) {
        JPanel card = UITheme.createRoundedCard(14);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    static void showError(Component parent, Exception ex) {
        String text = ex instanceof SQLException sql ? SqlErrorHelper.message(sql) : ex.getMessage();
        JOptionPane.showMessageDialog(parent, text, "İşlem yapılamadı", JOptionPane.ERROR_MESSAGE);
    }

    static String formatDate(LocalDateTime date) {
        return date.format(DATE_FORMAT);
    }

    // Formlardan gelen metinleri çevirir; hatalı girişte hangi alanın yanlış olduğunu söyler

    static String requireText(JTextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) throw new IllegalArgumentException(name + " boş bırakılamaz.");
        return text;
    }

    static int parseInt(JTextField field, String name) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " tam sayı olmalı.");
        }
    }

    static BigDecimal parseMoney(JTextField field, String name) {
        try {
            return new BigDecimal(field.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " sayı olmalı. Örnek: 75,50");
        }
    }

    static LocalDateTime parseDate(JTextField field, String name) {
        try {
            return LocalDateTime.parse(field.getText().trim(), DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(name + " gg.aa.yyyy ss:dd biçiminde olmalı. Örnek: 25.03.2027 14:00");
        }
    }
}
