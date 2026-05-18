package com.moviebooking.ui.admin;

import com.moviebooking.dao.BookingDao;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

public class ViewBookingsUI extends JPanel {
    private BookingDao bookingDao;
    private JTable table;
    private DefaultTableModel tableModel;

    public ViewBookingsUI() {
        bookingDao = new BookingDao();
        setupUI();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("All Bookings");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "User Name", "Movie", "Date", "Time", "Seats", "Total Amount", "Status"};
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
        List<Object[]> bookings = bookingDao.getAllBookingsDetails();
        for (Object[] row : bookings) {
            tableModel.addRow(row);
        }
    }
}
