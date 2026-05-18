package com.moviebooking.model;

import java.sql.Timestamp;

public class Booking {
    private int id;
    private int userId;
    private int showId;
    private double totalAmount;
    private Timestamp bookingDate;
    private String status;

    public Booking() {}

    public Booking(int id, int userId, int showId, double totalAmount, Timestamp bookingDate, String status) {
        this.id = id;
        this.userId = userId;
        this.showId = showId;
        this.totalAmount = totalAmount;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getShowId() { return showId; }
    public void setShowId(int showId) { this.showId = showId; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public Timestamp getBookingDate() { return bookingDate; }
    public void setBookingDate(Timestamp bookingDate) { this.bookingDate = bookingDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
