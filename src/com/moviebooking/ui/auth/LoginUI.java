package com.moviebooking.ui.auth;

import com.moviebooking.dao.UserDao;
import com.moviebooking.model.User;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.CustomPasswordField;
import com.moviebooking.ui.components.CustomTextField;
import com.moviebooking.ui.components.UITheme;
import com.moviebooking.utils.SessionManager;
// import com.moviebooking.ui.admin.AdminDashboardUI;
// import com.moviebooking.ui.user.UserDashboardUI;

import javax.swing.*;
import java.awt.*;

public class LoginUI extends JFrame {
    private CustomTextField emailField;
    private CustomPasswordField passwordField;
    private UserDao userDao;

    public LoginUI() {
        userDao = new UserDao();
        setupUI();
    }

    private void setupUI() {
        setTitle("Movie Booking System - Login");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());

        // Top Panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(UITheme.BG_DARK);
        topPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));
        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        topPanel.add(titleLabel);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel (Form)
        JPanel formPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        formPanel.setBackground(UITheme.BG_DARK);
        formPanel.setBorder(BorderFactory.createEmptyBorder(0, 40, 20, 40));

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setForeground(UITheme.TEXT_SECONDARY);
        emailField = new CustomTextField();

        JLabel pwdLabel = new JLabel("Password");
        pwdLabel.setForeground(UITheme.TEXT_SECONDARY);
        passwordField = new CustomPasswordField();

        formPanel.add(emailLabel);
        formPanel.add(emailField);
        formPanel.add(pwdLabel);
        formPanel.add(passwordField);

        // Links Panel
        JPanel linksPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        linksPanel.setBackground(UITheme.BG_DARK);
        JLabel forgotLabel = new JLabel("Forgot Password?");
        forgotLabel.setForeground(UITheme.PRIMARY_COLOR);
        forgotLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dispose();
                new ForgotPasswordUI().setVisible(true);
            }
        });
        linksPanel.add(forgotLabel);
        formPanel.add(linksPanel);

        add(formPanel, BorderLayout.CENTER);

        // Bottom Panel (Buttons)
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        bottomPanel.setBackground(UITheme.BG_DARK);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 40, 40, 40));

        CustomButton loginBtn = new CustomButton("Login", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        loginBtn.addActionListener(e -> handleLogin());

        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        registerPanel.setBackground(UITheme.BG_DARK);
        JLabel noAccountLabel = new JLabel("Don't have an account? ");
        noAccountLabel.setForeground(UITheme.TEXT_SECONDARY);
        JLabel registerLabel = new JLabel("Register here");
        registerLabel.setForeground(UITheme.PRIMARY_COLOR);
        registerLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dispose();
                new RegisterUI().setVisible(true);
            }
        });

        registerPanel.add(noAccountLabel);
        registerPanel.add(registerLabel);

        bottomPanel.add(loginBtn);
        bottomPanel.add(registerPanel);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = userDao.login(email, password);
        if (user != null) {
            SessionManager.setCurrentUser(user);
            dispose();
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                new com.moviebooking.ui.admin.AdminDashboardUI().setVisible(true);
            } else {
                new com.moviebooking.ui.user.UserDashboardUI().setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid email or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
