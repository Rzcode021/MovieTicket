package com.moviebooking.ui.user;

import com.moviebooking.dao.ShowDao;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Show;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.CustomTextField;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class SelectShowUI extends JPanel {
    private UserDashboardUI dashboard;
    private Movie movie;
    private ShowDao showDao;
    
    private CustomTextField dateField;
    private JPanel showsPanel;

    public SelectShowUI(UserDashboardUI dashboard, Movie movie) {
        this.dashboard = dashboard;
        this.movie = movie;
        this.showDao = new ShowDao();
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
        backBtn.addActionListener(e -> dashboard.showPanel(new BrowseMoviesUI(dashboard), "MOVIES"));
        
        JLabel titleLabel = new JLabel("Book Tickets: " + movie.getTitle());
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(backBtn, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // Date Selection
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        filterPanel.setBackground(UITheme.PANEL_DARK);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel dateLabel = new JLabel("Enter Date (YYYY-MM-DD): ");
        dateLabel.setForeground(UITheme.TEXT_SECONDARY);
        dateField = new CustomTextField();
        dateField.setPreferredSize(new Dimension(150, 30));
        dateField.setText(""); // Empty by default to show all
        
        CustomButton searchBtn = new CustomButton("Search", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        searchBtn.addActionListener(e -> loadShows());
        
        CustomButton clearBtn = new CustomButton("Show All", UITheme.PANEL_DARK, UITheme.BORDER_COLOR);
        clearBtn.addActionListener(e -> {
            dateField.setText("");
            loadShows();
        });

        filterPanel.add(dateLabel);
        filterPanel.add(dateField);
        filterPanel.add(searchBtn);
        filterPanel.add(clearBtn);

        // Shows list
        showsPanel = new JPanel();
        showsPanel.setLayout(new BoxLayout(showsPanel, BoxLayout.Y_AXIS));
        showsPanel.setBackground(UITheme.BG_DARK);
        
        JScrollPane scrollPane = new JScrollPane(showsPanel);
        scrollPane.setBorder(null);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(UITheme.BG_DARK);
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
        
        loadShows();
    }

    private void loadShows() {
        showsPanel.removeAll();
        try {
            String dateStr = dateField.getText().trim();
            List<Show> shows;
            
            if (dateStr.isEmpty()) {
                shows = showDao.getAllShowsByMovie(movie.getId());
            } else {
                Date searchDate = Date.valueOf(dateStr);
                shows = showDao.getShowsByMovieAndDate(movie.getId(), searchDate);
            }
            
            if (shows.isEmpty()) {
                JLabel noShows = new JLabel(dateStr.isEmpty() ? "No shows available for this movie." : "No shows available on this date.");
                noShows.setForeground(UITheme.DANGER);
                noShows.setFont(UITheme.FONT_SUBHEADING);
                showsPanel.add(noShows);
            } else {
                for (Show show : shows) {
                    showsPanel.add(createShowCard(show));
                    showsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                }
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid Date Format. Please use YYYY-MM-DD");
        }
        showsPanel.revalidate();
        showsPanel.repaint();
    }

    private JPanel createShowCard(Show show) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(UITheme.PANEL_DARK);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(800, 80));

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setBackground(UITheme.PANEL_DARK);
        JLabel timeLabel = new JLabel("Date: " + show.getShowDate() + " | Time: " + show.getShowTime() + " | Price: Rs." + show.getTicketPrice());
        timeLabel.setFont(UITheme.FONT_SUBHEADING);
        timeLabel.setForeground(UITheme.TEXT_PRIMARY);
        
        JLabel screenLabel = new JLabel("Screen ID: " + show.getScreenId());
        screenLabel.setForeground(UITheme.TEXT_SECONDARY);
        
        info.add(timeLabel);
        info.add(screenLabel);

        CustomButton selectBtn = new CustomButton("Select Seats", UITheme.SUCCESS, UITheme.SUCCESS.darker());
        selectBtn.setPreferredSize(new Dimension(150, 40));
        selectBtn.addActionListener(e -> {
            dashboard.showPanel(new SeatSelectionUI(dashboard, movie, show), "SEAT_SELECTION");
        });

        card.add(info, BorderLayout.CENTER);
        card.add(selectBtn, BorderLayout.EAST);
        return card;
    }
}
