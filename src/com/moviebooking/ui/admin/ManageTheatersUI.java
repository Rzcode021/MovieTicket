package com.moviebooking.ui.admin;

import com.moviebooking.dao.ScreenDao;
import com.moviebooking.dao.TheaterDao;
import com.moviebooking.model.Screen;
import com.moviebooking.model.Theater;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.CustomTextField;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageTheatersUI extends JPanel {
    private TheaterDao theaterDao;
    private ScreenDao screenDao;
    
    private JTable theaterTable;
    private DefaultTableModel theaterTableModel;
    
    private CustomTextField tNameField;
    private CustomTextField tLocField;
    private CustomTextField tContactField;

    public ManageTheatersUI() {
        theaterDao = new TheaterDao();
        screenDao = new ScreenDao();
        setupUI();
        loadTheaters();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Manage Theaters");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        add(titleLabel, BorderLayout.NORTH);

        // Center - Table
        String[] columns = {"ID", "Name", "Location", "Contact"};
        theaterTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        theaterTable = new JTable(theaterTableModel);
        setupTable(theaterTable);
        
        JScrollPane scrollPane = new JScrollPane(theaterTable);
        scrollPane.getViewport().setBackground(UITheme.PANEL_DARK);
        add(scrollPane, BorderLayout.CENTER);

        // East - Form
        JPanel formPanel = new JPanel(new GridLayout(8, 1, 5, 5));
        formPanel.setBackground(UITheme.BG_DARK);
        formPanel.setPreferredSize(new Dimension(300, 0));
        
        tNameField = new CustomTextField();
        tLocField = new CustomTextField();
        tContactField = new CustomTextField();

        addFormField(formPanel, "Theater Name", tNameField);
        addFormField(formPanel, "Location", tLocField);
        addFormField(formPanel, "Contact", tContactField);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBackground(UITheme.BG_DARK);
        
        CustomButton addBtn = new CustomButton("Add", UITheme.SUCCESS, UITheme.SUCCESS.darker());
        addBtn.addActionListener(e -> handleAddTheater());
        
        CustomButton delBtn = new CustomButton("Delete", UITheme.DANGER, UITheme.DANGER.darker());
        delBtn.addActionListener(e -> handleDeleteTheater());

        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        formPanel.add(btnPanel);
        
        CustomButton manageScreensBtn = new CustomButton("Manage Screens", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        manageScreensBtn.addActionListener(e -> handleManageScreens());
        formPanel.add(manageScreensBtn);

        add(formPanel, BorderLayout.EAST);
    }

    private void setupTable(JTable table) {
        table.setBackground(UITheme.PANEL_DARK);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setSelectionBackground(UITheme.PRIMARY_COLOR);
        table.setRowHeight(30);
        table.getTableHeader().setBackground(UITheme.BG_DARK);
        table.getTableHeader().setForeground(UITheme.TEXT_SECONDARY);
    }

    private void addFormField(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(label);
        panel.add(field);
    }

    private void loadTheaters() {
        theaterTableModel.setRowCount(0);
        List<Theater> theaters = theaterDao.getAllTheaters();
        for (Theater t : theaters) {
            theaterTableModel.addRow(new Object[]{t.getId(), t.getName(), t.getLocation(), t.getContact()});
        }
    }

    private void handleAddTheater() {
        String name = tNameField.getText().trim();
        String loc = tLocField.getText().trim();
        String contact = tContactField.getText().trim();

        if (name.isEmpty() || loc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Location are required.");
            return;
        }

        Theater t = new Theater(0, name, loc, contact);
        if (theaterDao.addTheater(t)) {
            JOptionPane.showMessageDialog(this, "Theater Added.");
            tNameField.setText(""); tLocField.setText(""); tContactField.setText("");
            loadTheaters();
        }
    }

    private void handleDeleteTheater() {
        int row = theaterTable.getSelectedRow();
        if (row == -1) return;
        int id = (int) theaterTableModel.getValueAt(row, 0);
        if (theaterDao.deleteTheater(id)) {
            loadTheaters();
        }
    }

    private void handleManageScreens() {
        int row = theaterTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a theater to manage screens.");
            return;
        }
        int tId = (int) theaterTableModel.getValueAt(row, 0);
        String tName = (String) theaterTableModel.getValueAt(row, 1);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Manage Screens - " + tName, true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(UITheme.BG_DARK);
        
        // Form to add screen
        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.setBackground(UITheme.BG_DARK);
        CustomTextField sNameField = new CustomTextField();
        CustomTextField rowsField = new CustomTextField();
        CustomTextField seatsField = new CustomTextField();
        
        form.add(new JLabel("Screen Name:") {{ setForeground(UITheme.TEXT_SECONDARY); }}); form.add(sNameField);
        form.add(new JLabel("Total Rows:") {{ setForeground(UITheme.TEXT_SECONDARY); }}); form.add(rowsField);
        form.add(new JLabel("Seats Per Row:") {{ setForeground(UITheme.TEXT_SECONDARY); }}); form.add(seatsField);
        
        CustomButton addSBtn = new CustomButton("Add Screen", UITheme.SUCCESS, UITheme.SUCCESS.darker());
        pnl.add(form, BorderLayout.NORTH);
        pnl.add(addSBtn, BorderLayout.SOUTH);
        
        addSBtn.addActionListener(e -> {
            try {
                Screen s = new Screen(0, tId, sNameField.getText(), Integer.parseInt(rowsField.getText()), Integer.parseInt(seatsField.getText()));
                screenDao.addScreen(s);
                JOptionPane.showMessageDialog(dialog, "Screen Added!");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input.");
            }
        });
        
        dialog.add(pnl);
        dialog.setVisible(true);
    }
}
