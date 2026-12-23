package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UITheme {
    // Olgun Modern SaaS Renk Paleti (Slate / Indigo)
    public static final Color BG_LIGHT      = new Color(241, 245, 249);
    public static final Color CARD_BG       = Color.WHITE;
    public static final Color PRIMARY       = new Color(79, 70, 229);    // Indigo
    public static final Color PRIMARY_HOVER = new Color(67, 56, 202);
    public static final Color DANGER        = new Color(220, 38, 38);
    public static final Color DANGER_HOVER  = new Color(185, 28, 28);
    public static final Color SUCCESS_BG    = new Color(220, 252, 231);
    public static final Color SUCCESS_FG    = new Color(22, 101, 52);
    public static final Color WARN_BG       = new Color(254, 226, 226);
    public static final Color WARN_FG       = new Color(153, 27, 27);
    public static final Color INFO_BG       = new Color(224, 231, 255);
    public static final Color INFO_FG       = new Color(55, 48, 163);
    public static final Color TEXT_MAIN     = new Color(15, 23, 42);
    public static final Color TEXT_MUTED    = new Color(100, 116, 139);
    public static final Color BORDER_COLOR  = new Color(226, 232, 240);
    public static final Color ROW_ALT       = new Color(248, 250, 252);

    // Fontlar
    public static final Font FONT_BRAND  = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_KPI    = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.BOLD, 11);

    // Yuvarlak köşeli + hover efektli buton
    public static JButton primaryButton(String text) {
        return roundedButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE, false);
    }

    public static JButton dangerButton(String text) {
        return roundedButton(text, DANGER, DANGER_HOVER, Color.WHITE, false);
    }

    public static JButton secondaryButton(String text) {
        return roundedButton(text, Color.WHITE, new Color(241, 245, 249), TEXT_MAIN, true);
    }

    private static JButton roundedButton(String text, Color bg, Color hover, Color fg, boolean bordered) {
        JButton btn = new JButton(text) {
            private Color currentBg = bg;
            {
                setOpaque(false);
                setContentAreaFilled(false);
                setFocusPainted(false);
                setBorderPainted(false);
                setForeground(fg);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setBorder(new EmptyBorder(9, 18, 9, 18));

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) { currentBg = hover; repaint(); }
                    @Override
                    public void mouseExited(MouseEvent e)  { currentBg = bg;    repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(currentBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (bordered) {
                    g2.setColor(BORDER_COLOR);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        return btn;
    }

    // Yuvarlak köşeli beyaz kart paneli
    public static JPanel createRoundedCard(int radius) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    // Üst KPI Özet Kartı
    public static JPanel createStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = createRoundedCard(14);
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel accentBar = new JPanel();
        accentBar.setPreferredSize(new Dimension(4, 0));
        accentBar.setBackground(accent);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(0, 12, 0, 0));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_SMALL);
        lblTitle.setForeground(TEXT_MUTED);

        valueLabel.setFont(FONT_KPI);
        valueLabel.setForeground(TEXT_MAIN);

        content.add(lblTitle);
        content.add(Box.createVerticalStrut(4));
        content.add(valueLabel);

        card.add(accentBar, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_MAIN);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_MAIN);
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(224, 231, 255));
        table.setSelectionForeground(TEXT_MAIN);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSelected, hasFocus, row, col);
                String text = val == null ? "" : val.toString();

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    c.setForeground(TEXT_MAIN);

                    // Otomatik renkli rozetler (durum / işlem türü)
                    if (text.equalsIgnoreCase("aktif") || text.contains("GELEN")) {
                        c.setBackground(SUCCESS_BG);
                        c.setForeground(SUCCESS_FG);
                    } else if (text.equalsIgnoreCase("iptal")) {
                        c.setBackground(WARN_BG);
                        c.setForeground(WARN_FG);
                    } else if (text.contains("SATIN ALMA") || text.contains("GİDEN")) {
                        c.setBackground(INFO_BG);
                        c.setForeground(INFO_FG);
                    }
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return c;
            }
        });
    }

    public static void setColumnWidths(JTable table, int... weights) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        int total = 0;
        for (int w : weights) total += w;

        // Tablo genişliğini pencereye göre orantılı dağıt
        for (int i = 0; i < weights.length && i < table.getColumnCount(); i++) {
            var col = table.getColumnModel().getColumn(i);
            int proportionalWidth = (int) Math.round((weights[i] / (double) total) * 1000.0);
            col.setMinWidth(40);
            col.setPreferredWidth(proportionalWidth);
        }
    }

    public static void setAppIcon(JFrame frame) {
        try {
            ImageIcon icon = new ImageIcon("src/logo.png");
            frame.setIconImage(icon.getImage());
        } catch (Exception ignored) {}
    }
}