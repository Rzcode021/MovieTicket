package com.moviebooking.ui.user;

import com.moviebooking.model.Booking;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Show;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BookingConfirmationUI extends JPanel {
    private UserDashboardUI dashboard;
    private Booking booking;
    private Movie movie;
    private Show show;
    private List<String> selectedSeats;
    private String txnId;

    public BookingConfirmationUI(UserDashboardUI dashboard, Booking booking, Movie movie, Show show, List<String> selectedSeats, String txnId) {
        this.dashboard = dashboard;
        this.booking = booking;
        this.movie = movie;
        this.show = show;
        this.selectedSeats = selectedSeats;
        this.txnId = txnId;
        setupUI();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JPanel centerPanel = new JPanel(new GridLayout(8, 1, 10, 10));
        centerPanel.setBackground(UITheme.PANEL_DARK);
        centerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.SUCCESS, 2),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        JLabel successLabel = new JLabel("Payment Successful!");
        successLabel.setFont(UITheme.FONT_HEADING);
        successLabel.setForeground(UITheme.SUCCESS);
        successLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel bkIdLabel = new JLabel("Booking ID: #" + booking.getId());
        bkIdLabel.setFont(UITheme.FONT_SUBHEADING);
        bkIdLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel movieLabel = new JLabel("Movie: " + movie.getTitle());
        movieLabel.setForeground(UITheme.TEXT_SECONDARY);

        JLabel showLabel = new JLabel("Show Time: " + show.getShowDate() + " " + show.getShowTime());
        showLabel.setForeground(UITheme.TEXT_SECONDARY);

        JLabel seatsLabel = new JLabel("Seats: " + String.join(", ", selectedSeats));
        seatsLabel.setForeground(UITheme.TEXT_SECONDARY);

        JLabel txnLabel = new JLabel("Txn ID: " + txnId);
        txnLabel.setForeground(UITheme.TEXT_SECONDARY);

        centerPanel.add(successLabel);
        centerPanel.add(bkIdLabel);
        centerPanel.add(movieLabel);
        centerPanel.add(showLabel);
        centerPanel.add(seatsLabel);
        centerPanel.add(txnLabel);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setBackground(UITheme.PANEL_DARK);
        
        CustomButton homeBtn = new CustomButton("Back to Home", UITheme.BG_DARK, UITheme.BORDER_COLOR);
        homeBtn.addActionListener(e -> dashboard.showPanel(new BrowseMoviesUI(dashboard), "MOVIES"));
        
        CustomButton dlBtn = new CustomButton("Download Ticket (PDF)", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        dlBtn.addActionListener(e -> downloadTicket());

        btnPanel.add(homeBtn);
        btnPanel.add(dlBtn);
        
        centerPanel.add(btnPanel);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BG_DARK);
        wrapper.add(centerPanel);

        add(wrapper, BorderLayout.CENTER);
        
        // Mock Email
        sendMockEmail();
    }
    
    private void sendMockEmail() {
        System.out.println("=========================================");
        System.out.println("MOCK EMAIL SENT TO: " + com.moviebooking.utils.SessionManager.getCurrentUser().getEmail());
        System.out.println("Subject: Ticket Confirmation - " + movie.getTitle());
        System.out.println("Body: Your tickets are booked! Seats: " + String.join(", ", selectedSeats));
        System.out.println("=========================================");
    }

    private void downloadTicket() {
        boolean success = com.moviebooking.utils.PDFGenerator.generateTicket(booking, movie, show, selectedSeats, txnId);
        if (success) {
            JOptionPane.showMessageDialog(this, "Ticket generated successfully! Check project directory for Ticket_Booking_" + booking.getId() + ".txt");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to generate ticket.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
