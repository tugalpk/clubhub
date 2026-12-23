package ui;

import entity.User;
import javax.swing.*;

public class AdminDashboard extends JFrame {
    private final User currentUser;

    public AdminDashboard(User user) {
        this.currentUser = user;
        setTitle("ClubHub - Admin Paneli (" + user.getTamAd() + ")");
        UITheme.setAppIcon(this);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
}