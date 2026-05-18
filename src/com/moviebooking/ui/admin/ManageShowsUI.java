package com.moviebooking.ui.admin;

import com.moviebooking.dao.MovieDao;
import com.moviebooking.dao.ScreenDao;
import com.moviebooking.dao.ShowDao;
import com.moviebooking.dao.TheaterDao;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Screen;
import com.moviebooking.model.Show;
import com.moviebooking.model.Theater;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.CustomComboBox;
import com.moviebooking.ui.components.CustomTextField;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

public class ManageShowsUI extends JPanel {
    private ShowDao showDao;
    private MovieDao movieDao;
    private TheaterDao theaterDao;
    private ScreenDao screenDao;

    private CustomComboBox<Movie> movieCombo;
    private CustomComboBox<Theater> theaterCombo;
    private CustomComboBox<Screen> screenCombo;
    private CustomTextField dateField; // Format: YYYY-MM-DD
    private CustomTextField timeField; // Format: HH:MM:SS
    private CustomTextField priceField;

    public ManageShowsUI() {
        showDao = new ShowDao();
        movieDao = new MovieDao();
        theaterDao = new TheaterDao();
        screenDao = new ScreenDao();
        setupUI();
        loadData();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Schedule Shows");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 15));
        formPanel.setBackground(UITheme.PANEL_DARK);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        movieCombo = new CustomComboBox<>();
        theaterCombo = new CustomComboBox<>();
        screenCombo = new CustomComboBox<>();
        
        theaterCombo.addActionListener(e -> {
            Theater t = (Theater) theaterCombo.getSelectedItem();
            if (t != null) {
                updateScreenCombo(t.getId());
            }
        });

        dateField = new CustomTextField();
        dateField.setText("2026-05-15"); // default
        timeField = new CustomTextField();
        timeField.setText("18:30:00");
        priceField = new CustomTextField();

        addComboField(formPanel, "Select Movie:", movieCombo);
        addComboField(formPanel, "Select Theater:", theaterCombo);
        addComboField(formPanel, "Select Screen:", screenCombo);
        
        addFormField(formPanel, "Show Date (YYYY-MM-DD):", dateField);
        addFormField(formPanel, "Show Time (HH:MM:SS):", timeField);
        addFormField(formPanel, "Ticket Price (Rs):", priceField);

        CustomButton scheduleBtn = new CustomButton("Schedule Show", UITheme.SUCCESS, UITheme.SUCCESS.darker());
        scheduleBtn.addActionListener(e -> handleScheduleShow());
        
        formPanel.add(new JLabel("")); // empty cell
        formPanel.add(scheduleBtn);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG_DARK);
        wrapper.add(formPanel, BorderLayout.NORTH);

        add(wrapper, BorderLayout.CENTER);

        // Add listener to reload data when this panel becomes visible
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
        panel.add(label);
        panel.add(field);
    }

    private void addComboField(JPanel panel, String labelText, JComboBox combo) {
        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT_SECONDARY);
        combo.setBackground(UITheme.BG_DARK);
        combo.setForeground(UITheme.TEXT_PRIMARY);
        panel.add(label);
        panel.add(combo);
    }

    private void loadData() {
        movieCombo.removeAllItems();
        List<Movie> movies = movieDao.getAllMovies();
        for (Movie m : movies) movieCombo.addItem(m);

        theaterCombo.removeAllItems();
        List<Theater> theaters = theaterDao.getAllTheaters();
        for (Theater t : theaters) theaterCombo.addItem(t);

        if (!theaters.isEmpty()) {
            updateScreenCombo(theaters.get(0).getId());
        }
    }

    private void updateScreenCombo(int theaterId) {
        screenCombo.removeAllItems();
        List<Screen> screens = screenDao.getScreensByTheaterId(theaterId);
        for (Screen s : screens) screenCombo.addItem(s);
    }

    private void handleScheduleShow() {
        try {
            Movie movie = (Movie) movieCombo.getSelectedItem();
            Screen screen = (Screen) screenCombo.getSelectedItem();
            
            if (movie == null || screen == null) {
                JOptionPane.showMessageDialog(this, "Movie and Screen must be selected.");
                return;
            }

            Date date = Date.valueOf(dateField.getText().trim());
            Time time = Time.valueOf(timeField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            Show show = new Show(0, movie.getId(), screen.getId(), date, time, price);
            if (showDao.addShow(show)) {
                JOptionPane.showMessageDialog(this, "Show Scheduled Successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to schedule show.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date/Time or Price format.");
        }
    }
}
