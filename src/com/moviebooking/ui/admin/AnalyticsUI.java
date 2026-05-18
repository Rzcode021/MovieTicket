package com.moviebooking.ui.admin;

import com.moviebooking.dao.BookingDao;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

public class AnalyticsUI extends JPanel {
    private BookingDao bookingDao;
    private JLabel totalSalesLabel;
    private JLabel totalBookingsLabel;
    private JLabel activeTicketsLabel;

    public AnalyticsUI() {
        bookingDao = new BookingDao();
        setupUI();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Analytics Dashboard");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        add(titleLabel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        statsPanel.setBackground(UITheme.BG_DARK);

        totalSalesLabel = createStatLabel("₹ 0");
        totalBookingsLabel = createStatLabel("0");
        activeTicketsLabel = createStatLabel("0");

        statsPanel.add(createStatCard("Total Sales", totalSalesLabel));
        statsPanel.add(createStatCard("Total Bookings", totalBookingsLabel));
        statsPanel.add(createStatCard("Active Tickets", activeTicketsLabel));

        add(statsPanel, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadData();
            }
        });
    }

    private JLabel createStatLabel(String defaultText) {
        JLabel label = new JLabel(defaultText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 36));
        label.setForeground(UITheme.SUCCESS);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(UITheme.PANEL_DARK);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_SUBHEADING);
        titleLabel.setForeground(UITheme.TEXT_SECONDARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void loadData() {
        List<Object[]> bookings = bookingDao.getAllBookingsDetails();
        
        double totalSales = 0;
        int activeTickets = 0;
        int totalBookings = bookings.size();

        for (Object[] row : bookings) {
            String status = (String) row[7];
            if ("CONFIRMED".equals(status)) {
                totalSales += (Double) row[6];
                
                String seats = (String) row[5];
                if (seats != null && !seats.isEmpty()) {
                    activeTickets += seats.split(",").length;
                }
            }
        }

        totalSalesLabel.setText("₹ " + String.format("%.2f", totalSales));
        totalBookingsLabel.setText(String.valueOf(totalBookings));
        activeTicketsLabel.setText(String.valueOf(activeTickets));
    }
}
