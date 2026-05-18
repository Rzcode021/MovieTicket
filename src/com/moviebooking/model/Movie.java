package com.moviebooking.model;

import java.sql.Timestamp;

public class Movie {
    private int id;
    private String title;
    private String genre;
    private String language;
    private int durationMins;
    private String description;
    private String posterPath;
    private Timestamp createdAt;

    public Movie() {}

    public Movie(int id, String title, String genre, String language, int durationMins, String description, String posterPath) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.language = language;
        this.durationMins = durationMins;
        this.description = description;
        this.posterPath = posterPath;
    }

    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public int getDurationMins() { return durationMins; }
    public void setDurationMins(int durationMins) { this.durationMins = durationMins; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPosterPath() { return posterPath; }
    public void setPosterPath(String posterPath) { this.posterPath = posterPath; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return title; 
    }
}
