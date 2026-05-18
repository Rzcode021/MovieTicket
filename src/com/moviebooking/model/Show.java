package com.moviebooking.model;

import java.sql.Date;
import java.sql.Time;

public class Show {
    private int id;
    private int movieId;
    private int screenId;
    private Date showDate;
    private Time showTime;
    private double ticketPrice;

    public Show() {}

    public Show(int id, int movieId, int screenId, Date showDate, Time showTime, double ticketPrice) {
        this.id = id;
        this.movieId = movieId;
        this.screenId = screenId;
        this.showDate = showDate;
        this.showTime = showTime;
        this.ticketPrice = ticketPrice;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }
    public int getScreenId() { return screenId; }
    public void setScreenId(int screenId) { this.screenId = screenId; }
    public Date getShowDate() { return showDate; }
    public void setShowDate(Date showDate) { this.showDate = showDate; }
    public Time getShowTime() { return showTime; }
    public void setShowTime(Time showTime) { this.showTime = showTime; }
    public double getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(double ticketPrice) { this.ticketPrice = ticketPrice; }

    @Override
    public String toString() {
        return showTime.toString() + " - Rs." + ticketPrice;
    }
}
