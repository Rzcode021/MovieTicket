package com.moviebooking.ui.auth;

import com.moviebooking.dao.UserDao;
import com.moviebooking.model.User;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.CustomPasswordField;
import com.moviebooking.ui.components.CustomTextField;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;

public class RegisterUI extends JFrame {
    private CustomTextField nameField;
    private CustomTextField emailField;
    private CustomTextField phoneField;
    private CustomPasswordField passwordField;
    private CustomPasswordField confirmPasswordField;
    private UserDao userDao;

    public RegisterUI() {
        userDao = new UserDao();
        setupUI();
    }

    private void setupUI() {
        setTitle("Movie Booking System - Register");
        setSize(400, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());

        // Top Panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(UITheme.BG_DARK);
        topPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 10, 0));
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        topPanel.add(titleLabel);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel (Form)
        JPanel formPanel = new JPanel(new GridLayout(10, 1, 5, 5));
        formPanel.setBackground(UITheme.BG_DARK);
        formPanel.setBorder(BorderFactory.createEmptyBorder(0, 40, 10, 40));

        nameField = new CustomTextField();
        emailField = new CustomTextField();
        phoneField = new CustomTextField();
        passwordField = new CustomPasswordField();
        confirmPasswordField = new CustomPasswordField();

        addFormField(formPanel, "Full Name", nameField);
        addFormField(formPanel, "Email Address", emailField);
        addFormField(formPanel, "Phone Number", phoneField);
        addFormField(formPanel, "Password", passwordField);
        addFormField(formPanel, "Confirm Password", confirmPasswordField);

        add(formPanel, BorderLayout.CENTER);

        // Bottom Panel
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        bottomPanel.setBackground(UITheme.BG_DARK);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 40, 30, 40));

        CustomButton registerBtn = new CustomButton("Register", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        registerBtn.addActionListener(e -> handleRegister());

        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginPanel.setBackground(UITheme.BG_DARK);
        JLabel hasAccountLabel = new JLabel("Already have an account? ");
        hasAccountLabel.setForeground(UITheme.TEXT_SECONDARY);
        JLabel loginLabel = new JLabel("Login here");
        loginLabel.setForeground(UITheme.PRIMARY_COLOR);
        loginLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dispose();
                new LoginUI().setVisible(true);
            }
        });

        loginPanel.add(hasAccountLabel);
        loginPanel.add(loginLabel);

        bottomPanel.add(registerBtn);
        bottomPanel.add(loginPanel);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void addFormField(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(label);
        panel.add(field);
    }

    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }

        if (userDao.checkEmailExists(email)) {
            JOptionPane.showMessageDialog(this, "Email is already registered.");
            return;
        }

        User newUser = new User(0, name, email, password, phone, "USER", null);
        if (userDao.registerUser(newUser)) {
            JOptionPane.showMessageDialog(this, "Registration Successful! Please login.");
            dispose();
            new LoginUI().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
