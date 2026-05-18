package com.moviebooking.ui.user;

import com.moviebooking.dao.UserDao;
import com.moviebooking.model.User;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.CustomPasswordField;
import com.moviebooking.ui.components.CustomTextField;
import com.moviebooking.ui.components.UITheme;
import com.moviebooking.utils.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class UserProfileUI extends JPanel {
    private CustomTextField nameField;
    private CustomTextField emailField;
    private CustomTextField phoneField;
    private CustomPasswordField passwordField;
    private UserDao userDao;

    public UserProfileUI() {
        userDao = new UserDao();
        setupUI();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Profile Settings");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UITheme.BG_DARK);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 20));
        formPanel.setBackground(UITheme.PANEL_DARK);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
        formPanel.setPreferredSize(new Dimension(500, 350));

        nameField = new CustomTextField();
        emailField = new CustomTextField();
        emailField.setEnabled(false); // Email cannot be changed
        phoneField = new CustomTextField();
        passwordField = new CustomPasswordField();

        addFormField(formPanel, "Full Name:", nameField);
        addFormField(formPanel, "Email (Read-only):", emailField);
        addFormField(formPanel, "Phone Number:", phoneField);
        addFormField(formPanel, "Password:", passwordField);

        CustomButton updateBtn = new CustomButton("Save Changes", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        updateBtn.addActionListener(e -> updateProfile());

        formPanel.add(new JLabel("")); // Spacer
        formPanel.add(updateBtn);

        centerWrapper.add(formPanel);
        add(centerWrapper, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadData();
            }
        });
    }

    private void addFormField(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT_SECONDARY);
        label.setFont(UITheme.FONT_REGULAR);
        panel.add(label);
        panel.add(field);
    }

    private void loadData() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            nameField.setText(currentUser.getName());
            emailField.setText(currentUser.getEmail());
            phoneField.setText(currentUser.getPhone());
            passwordField.setText(currentUser.getPassword());
        }
    }

    private void updateProfile() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User currentUser = SessionManager.getCurrentUser();
        currentUser.setName(name);
        currentUser.setPhone(phone);
        currentUser.setPassword(password);

        if (userDao.updateUserProfile(currentUser)) {
            JOptionPane.showMessageDialog(this, "Profile updated successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update profile.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
