package com.moviebooking.ui.user;

import com.moviebooking.dao.BookingDao;
import com.moviebooking.dao.PaymentDao;
import com.moviebooking.model.Booking;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Payment;
import com.moviebooking.model.Show;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.CustomComboBox;
import com.moviebooking.ui.components.UITheme;
import com.moviebooking.utils.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.UUID;

public class PaymentUI extends JPanel {
    private UserDashboardUI dashboard;
    private Movie movie;
    private Show show;
    private List<String> selectedSeats;
    private double totalAmount;
    
    private CustomComboBox<String> methodCombo;

    public PaymentUI(UserDashboardUI dashboard, Movie movie, Show show, List<String> selectedSeats, double totalAmount) {
        this.dashboard = dashboard;
        this.movie = movie;
        this.show = show;
        this.selectedSeats = selectedSeats;
        this.totalAmount = totalAmount;
        setupUI();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.BG_DARK);
        CustomButton backBtn = new CustomButton("< Back", UITheme.PANEL_DARK, UITheme.BORDER_COLOR);
        backBtn.addActionListener(e -> dashboard.showPanel(new SeatSelectionUI(dashboard, movie, show), "SEAT_SELECTION"));
        
        JLabel titleLabel = new JLabel("Payment Gateway");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(backBtn, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // Center Content
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UITheme.BG_DARK);

        JPanel payPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        payPanel.setBackground(UITheme.PANEL_DARK);
        payPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));
        payPanel.setPreferredSize(new Dimension(400, 300));

        JLabel summaryTitle = new JLabel("Booking Summary");
        summaryTitle.setFont(UITheme.FONT_SUBHEADING);
        summaryTitle.setForeground(UITheme.TEXT_PRIMARY);
        
        JLabel movieDesc = new JLabel(movie.getTitle() + " | " + show.getShowDate() + " " + show.getShowTime());
        movieDesc.setForeground(UITheme.TEXT_SECONDARY);
        
        JLabel seatsDesc = new JLabel("Seats: " + String.join(", ", selectedSeats));
        seatsDesc.setForeground(UITheme.TEXT_SECONDARY);
        
        JLabel amtDesc = new JLabel("Total Amount: Rs. " + totalAmount);
        amtDesc.setFont(UITheme.FONT_SUBHEADING);
        amtDesc.setForeground(UITheme.SUCCESS);

        methodCombo = new CustomComboBox<>(new String[]{"UPI", "CARD", "CASH"});

        CustomButton payBtn = new CustomButton("Pay Now", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        payBtn.addActionListener(e -> processPayment());

        payPanel.add(summaryTitle);
        payPanel.add(movieDesc);
        payPanel.add(seatsDesc);
        payPanel.add(amtDesc);
        payPanel.add(methodCombo);
        payPanel.add(payBtn);

        centerWrapper.add(payPanel);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private void processPayment() {
        // Simulate payment processing delay
        JOptionPane.showMessageDialog(this, "Processing Payment... Please wait.", "Processing", JOptionPane.INFORMATION_MESSAGE);

        // 1. Create Booking
        BookingDao bookingDao = new BookingDao();
        Booking booking = new Booking(0, SessionManager.getCurrentUser().getId(), show.getId(), totalAmount, null, "CONFIRMED");
        int bookingId = bookingDao.createBooking(booking, selectedSeats);

        if (bookingId != -1) {
            // 2. Record Payment
            PaymentDao paymentDao = new PaymentDao();
            String method = (String) methodCombo.getSelectedItem();
            String txnId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            Payment payment = new Payment(0, bookingId, totalAmount, method, txnId, null, "SUCCESS");
            paymentDao.addPayment(payment);

            // 3. Move to Confirmation
            booking.setId(bookingId); // Set generated ID
            dashboard.showPanel(new BookingConfirmationUI(dashboard, booking, movie, show, selectedSeats, txnId), "CONFIRMATION");
        } else {
            JOptionPane.showMessageDialog(this, "Booking Failed. Seats might have been taken.", "Error", JOptionPane.ERROR_MESSAGE);
            dashboard.showPanel(new SeatSelectionUI(dashboard, movie, show), "SEAT_SELECTION");
        }
    }
}
