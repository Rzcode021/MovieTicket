package com.moviebooking.ui.admin;

import com.moviebooking.dao.MovieDao;
import com.moviebooking.model.Movie;
import com.moviebooking.ui.components.CustomButton;
import com.moviebooking.ui.components.CustomTextField;
import com.moviebooking.ui.components.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageMoviesUI extends JPanel {
    private MovieDao movieDao;
    private JTable movieTable;
    private DefaultTableModel tableModel;

    private CustomTextField titleField;
    private CustomTextField genreField;
    private CustomTextField langField;
    private CustomTextField durationField;
    private JTextArea descArea;
    private String posterPath = "";

    public ManageMoviesUI() {
        movieDao = new MovieDao();
        setupUI();
        loadMovies();
    }

    private void setupUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top - Title
        JLabel titleLabel = new JLabel("Manage Movies");
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        add(titleLabel, BorderLayout.NORTH);

        // Center - Table
        String[] columns = {"ID", "Title", "Genre", "Language", "Duration (mins)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        movieTable = new JTable(tableModel);
        movieTable.setBackground(UITheme.PANEL_DARK);
        movieTable.setForeground(UITheme.TEXT_PRIMARY);
        movieTable.setSelectionBackground(UITheme.PRIMARY_COLOR);
        movieTable.setRowHeight(30);
        movieTable.getTableHeader().setBackground(UITheme.BG_DARK);
        movieTable.getTableHeader().setForeground(UITheme.TEXT_SECONDARY);
        movieTable.getTableHeader().setFont(UITheme.FONT_SUBHEADING);
        
        JScrollPane scrollPane = new JScrollPane(movieTable);
        scrollPane.getViewport().setBackground(UITheme.PANEL_DARK);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        add(scrollPane, BorderLayout.CENTER);

        // East - Form
        JPanel formPanel = new JPanel(new GridLayout(12, 1, 5, 5));
        formPanel.setBackground(UITheme.BG_DARK);
        formPanel.setPreferredSize(new Dimension(300, 0));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        titleField = new CustomTextField();
        genreField = new CustomTextField();
        langField = new CustomTextField();
        durationField = new CustomTextField();
        descArea = new JTextArea(3, 20);
        descArea.setBackground(UITheme.PANEL_DARK);
        descArea.setForeground(UITheme.TEXT_PRIMARY);
        descArea.setCaretColor(UITheme.TEXT_PRIMARY);

        addFormField(formPanel, "Title", titleField);
        addFormField(formPanel, "Genre", genreField);
        addFormField(formPanel, "Language", langField);
        addFormField(formPanel, "Duration (mins)", durationField);
        
        JLabel descLabel = new JLabel("Description");
        descLabel.setForeground(UITheme.TEXT_SECONDARY);
        formPanel.add(descLabel);
        formPanel.add(new JScrollPane(descArea));

        CustomButton uploadBtn = new CustomButton("Upload Poster", UITheme.PANEL_DARK, UITheme.BORDER_COLOR);
        uploadBtn.addActionListener(e -> handlePosterUpload());
        formPanel.add(uploadBtn);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBackground(UITheme.BG_DARK);
        
        CustomButton addBtn = new CustomButton("Add", UITheme.SUCCESS, UITheme.SUCCESS.darker());
        addBtn.addActionListener(e -> handleAddMovie());
        
        CustomButton delBtn = new CustomButton("Delete", UITheme.DANGER, UITheme.DANGER.darker());
        delBtn.addActionListener(e -> handleDeleteMovie());

        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        formPanel.add(btnPanel);

        add(formPanel, BorderLayout.EAST);
    }

    private void addFormField(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(label);
        panel.add(field);
    }

    private void loadMovies() {
        tableModel.setRowCount(0);
        List<Movie> movies = movieDao.getAllMovies();
        for (Movie m : movies) {
            tableModel.addRow(new Object[]{m.getId(), m.getTitle(), m.getGenre(), m.getLanguage(), m.getDurationMins()});
        }
    }

    private void handlePosterUpload() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            posterPath = fileChooser.getSelectedFile().getAbsolutePath();
            JOptionPane.showMessageDialog(this, "Poster selected: " + fileChooser.getSelectedFile().getName());
        }
    }

    private void handleAddMovie() {
        try {
            String title = titleField.getText().trim();
            String genre = genreField.getText().trim();
            String lang = langField.getText().trim();
            int duration = Integer.parseInt(durationField.getText().trim());
            String desc = descArea.getText().trim();

            if (title.isEmpty() || genre.isEmpty() || lang.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill required fields.");
                return;
            }

            Movie movie = new Movie(0, title, genre, lang, duration, desc, posterPath);
            if (movieDao.addMovie(movie)) {
                JOptionPane.showMessageDialog(this, "Movie Added Successfully!");
                clearForm();
                loadMovies();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add movie.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid duration.");
        }
    }

    private void handleDeleteMovie() {
        int row = movieTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a movie to delete.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this movie?");
        if (confirm == JOptionPane.YES_OPTION) {
            if (movieDao.deleteMovie(id)) {
                JOptionPane.showMessageDialog(this, "Movie Deleted!");
                loadMovies();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete.");
            }
        }
    }

    private void clearForm() {
        titleField.setText("");
        genreField.setText("");
        langField.setText("");
        durationField.setText("");
        descArea.setText("");
        posterPath = "";
    }
}
