package com.moviebooking.ui.admin;

import com.moviebooking.ui.auth.LoginUI;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.UITheme;
import com.moviebooking.utils.SessionManager;

import javax.swing.*;
import java.awt.*;

public class AdminDashboardUI extends JFrame {
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public AdminDashboardUI() {
        if (!SessionManager.isAdmin()) {
            dispose();
            new LoginUI().setVisible(true);
            return;
        }
        setupUI();
    }

    private void setupUI() {
        setTitle("Admin Dashboard - Movie Booking System");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.PANEL_DARK);
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Admin Panel");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel welcomeLabel = new JLabel("Hi, " + SessionManager.getCurrentUser().getName());
        welcomeLabel.setFont(UITheme.FONT_REGULAR);
        welcomeLabel.setForeground(UITheme.TEXT_SECONDARY);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(titleLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(welcomeLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        // Navigation Buttons
        sidebar.add(createNavButton("Movies", "MOVIES"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebar.add(createNavButton("Theaters", "THEATERS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebar.add(createNavButton("Shows", "SHOWS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebar.add(createNavButton("Bookings", "BOOKINGS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebar.add(createNavButton("Analytics", "ANALYTICS"));
        
        sidebar.add(Box.createVerticalGlue());

        CustomButton logoutBtn = new CustomButton("Logout", UITheme.DANGER, UITheme.DANGER.darker());
        logoutBtn.setMaximumSize(new Dimension(200, 40));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            SessionManager.logout();
            dispose();
            new LoginUI().setVisible(true);
        });
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // Content Area with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.BG_DARK);
        
        // Add modules to card layout
        contentPanel.add(new ManageMoviesUI(), "MOVIES");
        contentPanel.add(new ManageTheatersUI(), "THEATERS");
        contentPanel.add(new ManageShowsUI(), "SHOWS");
        contentPanel.add(new ViewBookingsUI(), "BOOKINGS");
        contentPanel.add(new AnalyticsUI(), "ANALYTICS");

        add(contentPanel, BorderLayout.CENTER);
    }

    private CustomButton createNavButton(String text, String cardName) {
        CustomButton btn = new CustomButton(text, UITheme.BG_DARK, UITheme.PRIMARY_HOVER);
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(e -> cardLayout.show(contentPanel, cardName));
        return btn;
    }

    private JPanel createPlaceholderPanel(String text) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_DARK);
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_HEADING);
        label.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(label);
        return panel;
    }
}
