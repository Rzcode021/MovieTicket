package com.moviebooking.ui.user;

import com.moviebooking.dao.BookingDao;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.UITheme;
import com.moviebooking.utils.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

public class MyBookingsUI extends JPanel {
    private BookingDao bookingDao;
    private JTable table;
    private DefaultTableModel tableModel;

    public MyBookingsUI() {
        bookingDao = new BookingDao();
        setupUI();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.BG_DARK);

        JLabel titleLabel = new JLabel("My Bookings");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        CustomButton cancelBtn = new CustomButton("Cancel Selected Booking", UITheme.DANGER, UITheme.DANGER.darker());
        cancelBtn.addActionListener(e -> cancelBooking());
        headerPanel.add(cancelBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Movie", "Date", "Time", "Seats", "Total Amount", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setBackground(UITheme.PANEL_DARK);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setFont(UITheme.FONT_REGULAR);
        table.setRowHeight(35);
        table.setGridColor(UITheme.BORDER_COLOR);
        table.setSelectionBackground(UITheme.PRIMARY_COLOR);
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(UITheme.BG_DARK);
        header.setForeground(UITheme.TEXT_PRIMARY);
        header.setFont(UITheme.FONT_SUBHEADING);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(UITheme.BG_DARK);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        add(scrollPane, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadData();
            }
        });
    }

    private void loadData() {
        tableModel.setRowCount(0);
        int userId = SessionManager.getCurrentUser().getId();
        List<Object[]> bookings = bookingDao.getMyBookingsDetails(userId);
        for (Object[] row : bookings) {
            tableModel.addRow(row);
        }
    }

    private void cancelBooking() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = (String) tableModel.getValueAt(selectedRow, 6);
        if ("CANCELLED".equals(status)) {
            JOptionPane.showMessageDialog(this, "This booking is already cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this booking?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int bookingId = (int) tableModel.getValueAt(selectedRow, 0);
            if (bookingDao.cancelBooking(bookingId)) {
                JOptionPane.showMessageDialog(this, "Booking cancelled successfully.");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to cancel booking.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
