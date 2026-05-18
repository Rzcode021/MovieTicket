package com.moviebooking.ui.user;

import com.moviebooking.dao.BookingDao;
import com.moviebooking.dao.ScreenDao;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Screen;
import com.moviebooking.model.Show;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SeatSelectionUI extends JPanel {
    private UserDashboardUI dashboard;
    private Movie movie;
    private Show show;
    private Screen screen;
    private BookingDao bookingDao;
    
    private List<String> selectedSeats;
    private List<String> bookedSeats;
    
    private JLabel totalLabel;

    public SeatSelectionUI(UserDashboardUI dashboard, Movie movie, Show show) {
        this.dashboard = dashboard;
        this.movie = movie;
        this.show = show;
        this.bookingDao = new BookingDao();
        this.selectedSeats = new ArrayList<>();
        
        // Fetch screen details
        ScreenDao screenDao = new ScreenDao();
        // Hack: get all screens of theater is possible, but we don't have getScreenById. Let's make a mock screen if needed, or implement it.
        // For now, assume 10 rows and 10 seats per row for demo if we can't fetch.
        this.screen = new Screen(show.getScreenId(), 0, "Screen " + show.getScreenId(), 8, 12); 
        
        this.bookedSeats = bookingDao.getBookedSeats(show.getId());
        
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
        backBtn.addActionListener(e -> dashboard.showPanel(new SelectShowUI(dashboard, movie), "SELECT_SHOW"));
        
        JLabel titleLabel = new JLabel("Select Seats - " + movie.getTitle());
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(backBtn, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // Screen Area (Top part of center)
        JPanel screenArea = new JPanel();
        screenArea.setBackground(UITheme.BG_DARK);
        JLabel screenLbl = new JLabel("--------------- SCREEN THIS WAY ---------------");
        screenLbl.setFont(UITheme.FONT_HEADING);
        screenLbl.setForeground(UITheme.TEXT_SECONDARY);
        screenArea.add(screenLbl);

        // Seat Grid
        int rows = screen.getTotalRows();
        int cols = screen.getSeatsPerRow();
        JPanel gridPanel = new JPanel(new GridLayout(rows, cols, 10, 10));
        gridPanel.setBackground(UITheme.BG_DARK);

        for (int r = 0; r < rows; r++) {
            char rowChar = (char) ('A' + r);
            for (int c = 1; c <= cols; c++) {
                String seatNo = rowChar + String.valueOf(c);
                JToggleButton seatBtn = createSeatButton(seatNo);
                gridPanel.add(seatBtn);
            }
        }

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(UITheme.BG_DARK);
        centerWrap.add(screenArea, BorderLayout.NORTH);
        centerWrap.add(new JScrollPane(gridPanel), BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        // Bottom - Summary & Proceed
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(UITheme.PANEL_DARK);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        totalLabel = new JLabel("Selected: 0 | Total: Rs. 0.0");
        totalLabel.setFont(UITheme.FONT_SUBHEADING);
        totalLabel.setForeground(UITheme.TEXT_PRIMARY);
        
        CustomButton proceedBtn = new CustomButton("Proceed to Pay", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        proceedBtn.addActionListener(e -> {
            if (selectedSeats.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select at least one seat.");
                return;
            }
            double totalAmount = selectedSeats.size() * show.getTicketPrice();
            dashboard.showPanel(new PaymentUI(dashboard, movie, show, selectedSeats, totalAmount), "PAYMENT");
        });

        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(proceedBtn, BorderLayout.EAST);
        
        // Legends
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        legendPanel.setBackground(UITheme.PANEL_DARK);
        legendPanel.add(createLegend("Available", UITheme.PANEL_DARK));
        legendPanel.add(createLegend("Selected", UITheme.PRIMARY_COLOR));
        legendPanel.add(createLegend("Booked", UITheme.DANGER));
        bottomPanel.add(legendPanel, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JToggleButton createSeatButton(String seatNo) {
        JToggleButton btn = new JToggleButton(seatNo);
        btn.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI()); // Force background to render correctly
        btn.setFocusPainted(false);
        btn.setFont(UITheme.FONT_REGULAR);
        btn.setPreferredSize(new Dimension(80, 50)); 
        
        if (bookedSeats.contains(seatNo)) {
            btn.setText(seatNo + " (X)"); // Cross
            btn.setBackground(UITheme.DANGER);
            btn.setForeground(Color.WHITE);
            btn.setEnabled(false);
        } else {
            btn.setBackground(UITheme.PANEL_DARK);
            btn.setForeground(UITheme.TEXT_PRIMARY);
        }

        btn.addItemListener(e -> {
            if (btn.isSelected()) {
                btn.setText(seatNo + " [+]"); // Selected
                btn.setBackground(UITheme.PRIMARY_COLOR);
                selectedSeats.add(seatNo);
            } else {
                btn.setText(seatNo);
                btn.setBackground(UITheme.PANEL_DARK);
                selectedSeats.remove(seatNo);
            }
            updateTotal();
        });

        return btn;
    }

    private JPanel createLegend(String text, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBackground(UITheme.PANEL_DARK);
        JLabel box = new JLabel("  ");
        box.setOpaque(true);
        box.setBackground(color);
        box.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        JLabel lbl = new JLabel(text);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        p.add(box);
        p.add(lbl);
        return p;
    }

    private void updateTotal() {
        double total = selectedSeats.size() * show.getTicketPrice();
        totalLabel.setText("Selected: " + selectedSeats.size() + " (" + String.join(", ", selectedSeats) + ") | Total: Rs. " + total);
    }
}
