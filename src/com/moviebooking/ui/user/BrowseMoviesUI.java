package com.moviebooking.ui.user;

import com.moviebooking.dao.MovieDao;
import com.moviebooking.model.Movie;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BrowseMoviesUI extends JPanel {
    private MovieDao movieDao;
    private UserDashboardUI dashboard;

    public BrowseMoviesUI(UserDashboardUI dashboard) {
        this.dashboard = dashboard;
        this.movieDao = new MovieDao();
        setupUI();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Now Showing");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        add(titleLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 20, 20));
        gridPanel.setBackground(UITheme.BG_DARK);

        List<Movie> movies = movieDao.getAllMovies();
        for (Movie m : movies) {
            gridPanel.add(createMovieCard(m));
        }

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createMovieCard(Movie movie) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(UITheme.PANEL_DARK);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Placeholder for poster
        JLabel posterLabel = new JLabel("Poster", SwingConstants.CENTER);
        posterLabel.setPreferredSize(new Dimension(200, 300));
        posterLabel.setOpaque(true);
        posterLabel.setBackground(Color.DARK_GRAY);
        posterLabel.setForeground(Color.WHITE);
        
        // If poster path exists, attempt to load it
        if (movie.getPosterPath() != null && !movie.getPosterPath().isEmpty()) {
            try {
                ImageIcon icon = new ImageIcon(movie.getPosterPath());
                Image img = icon.getImage().getScaledInstance(200, 300, Image.SCALE_SMOOTH);
                posterLabel.setIcon(new ImageIcon(img));
                posterLabel.setText("");
            } catch (Exception e) {
                // Keep placeholder text
            }
        }
        
        card.add(posterLabel, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        infoPanel.setBackground(UITheme.PANEL_DARK);
        
        JLabel titleLabel = new JLabel(movie.getTitle());
        titleLabel.setFont(UITheme.FONT_SUBHEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        
        JLabel genreLabel = new JLabel(movie.getGenre() + " | " + movie.getLanguage());
        genreLabel.setForeground(UITheme.TEXT_SECONDARY);
        
        JLabel durLabel = new JLabel(movie.getDurationMins() + " mins");
        durLabel.setForeground(UITheme.TEXT_SECONDARY);

        CustomButton bookBtn = new CustomButton("Book Tickets", UITheme.PRIMARY_COLOR, UITheme.PRIMARY_HOVER);
        bookBtn.addActionListener(e -> {
            dashboard.showPanel(new SelectShowUI(dashboard, movie), "SELECT_SHOW");
        });

        infoPanel.add(titleLabel);
        infoPanel.add(genreLabel);
        infoPanel.add(durLabel);
        infoPanel.add(bookBtn);

        card.add(infoPanel, BorderLayout.SOUTH);
        return card;
    }
}
