package ui;

import entity.User;
import service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginForm extends JFrame {
    private final AuthService authService = new AuthService();
    private JTextField txtEmail;
    private JPasswordField txtPassword;

    public LoginForm() {
        setTitle("ClubHub - Giriş");
        UITheme.setAppIcon(this);
        setSize(460, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UITheme.BG_LIGHT);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(32, 36, 32, 36)
        ));
        card.setPreferredSize(new Dimension(380, 330));

        JLabel lblBrand = new JLabel("ClubHub");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblBrand.setForeground(UITheme.PRIMARY);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Öğrenci Kulübü Etkinlik ve Bilet Sistemi");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEmail = new JLabel("E-posta");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEmail.setForeground(UITheme.TEXT_MAIN);
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtEmail = new JTextField("ahmet.yilmaz@std.yildiz.edu.tr");
        UITheme.styleTextField(txtEmail);
        txtEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPass = new JLabel("Şifre");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(UITheme.TEXT_MAIN);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField("123456");
        UITheme.styleTextField(txtPassword);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogin = UITheme.primaryButton("Giriş Yap");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> handleLogin());

        card.add(lblBrand);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSub);
        card.add(Box.createVerticalStrut(24));
        card.add(lblEmail);
        card.add(Box.createVerticalStrut(6));
        card.add(txtEmail);
        card.add(Box.createVerticalStrut(14));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(22));
        card.add(btnLogin);

        root.add(card);
        add(root);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void handleLogin() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());

        try {
            User user = authService.login(email, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "E-posta veya şifre hatalı!", "Giriş Başarısız", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if ("admin".equalsIgnoreCase(user.getRol())) {
                new AdminDashboard(user).setVisible(true);
            } else {
                new UserDashboard(user).setVisible(true);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Bağlantı/Giriş Hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}