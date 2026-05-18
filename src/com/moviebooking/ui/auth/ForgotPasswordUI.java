package com.moviebooking.ui.auth;

import com.moviebooking.dao.UserDao;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.CustomPasswordField;
import com.moviebooking.ui.components.CustomTextField;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;

public class ForgotPasswordUI extends JFrame {
    private CustomTextField emailField;
    private CustomPasswordField newPasswordField;
    private CustomPasswordField confirmPasswordField;
    private UserDao userDao;

    public ForgotPasswordUI() {
        userDao = new UserDao();
        setupUI();
    }

    private void setupUI() {
        setTitle("Movie Booking System - Reset Password");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());

        // Top Panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(UITheme.BG_DARK);
        topPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 10, 0));
        JLabel titleLabel = new JLabel("Reset Password");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        topPanel.add(titleLabel);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel (Form)
        JPanel formPanel = new JPanel(new GridLayout(6, 1, 5, 5));
        formPanel.setBackground(UITheme.BG_DARK);
        formPanel.setBorder(BorderFactory.createEmptyBorder(0, 40, 10, 40));

        emailField = new CustomTextField();
        newPasswordField = new CustomPasswordField();
        confirmPasswordField = new CustomPasswordField();

        addFormField(formPanel, "Email Address", emailField);
        addFormField(formPanel, "New Password", newPasswordField);
        addFormField(formPanel, "Confirm New Password", confirmPasswordField);

        add(formPanel, BorderLayout.CENTER);

        // Bottom Panel
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        bottomPanel.setBackground(UITheme.BG_DARK);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 40, 30, 40));

        CustomButton resetBtn = new CustomButton("Reset Password", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        resetBtn.addActionListener(e -> handleReset());

        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginPanel.setBackground(UITheme.BG_DARK);
        JLabel backLabel = new JLabel("Back to Login");
        backLabel.setForeground(UITheme.PRIMARY_COLOR);
        backLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dispose();
                new LoginUI().setVisible(true);
            }
        });

        loginPanel.add(backLabel);
        bottomPanel.add(resetBtn);
        bottomPanel.add(loginPanel);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void addFormField(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(label);
        panel.add(field);
    }

    private void handleReset() {
        String email = emailField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (email.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }

        if (userDao.checkEmailExists(email)) {
            if (userDao.updatePassword(email, newPassword)) {
                JOptionPane.showMessageDialog(this, "Password updated successfully. Please login.");
                dispose();
                new LoginUI().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Email not found in our records.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
