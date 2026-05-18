package com.moviebooking.model;

public class Screen {
    private int id;
    private int theaterId;
    private String name;
    private int totalRows;
    private int seatsPerRow;

    public Screen() {}

    public Screen(int id, int theaterId, String name, int totalRows, int seatsPerRow) {
        this.id = id;
        this.theaterId = theaterId;
        this.name = name;
        this.totalRows = totalRows;
        this.seatsPerRow = seatsPerRow;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTheaterId() { return theaterId; }
    public void setTheaterId(int theaterId) { this.theaterId = theaterId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getTotalRows() { return totalRows; }
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }
    public int getSeatsPerRow() { return seatsPerRow; }
    public void setSeatsPerRow(int seatsPerRow) { this.seatsPerRow = seatsPerRow; }

    @Override
    public String toString() {
        return name;
    }
}
