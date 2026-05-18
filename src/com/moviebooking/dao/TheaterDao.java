package com.moviebooking.dao;

import com.moviebooking.db.DatabaseConnection;
import com.moviebooking.model.Theater;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TheaterDao {

    public boolean addTheater(Theater theater) {
        String sql = "INSERT INTO theaters (name, location, contact) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, theater.getName());
            stmt.setString(2, theater.getLocation());
            stmt.setString(3, theater.getContact());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Theater> getAllTheaters() {
        List<Theater> theaters = new ArrayList<>();
        String sql = "SELECT * FROM theaters";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                theaters.add(new Theater(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("location"),
                    rs.getString("contact")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return theaters;
    }

    public boolean updateTheater(Theater theater) {
        String sql = "UPDATE theaters SET name=?, location=?, contact=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, theater.getName());
            stmt.setString(2, theater.getLocation());
            stmt.setString(3, theater.getContact());
            stmt.setInt(4, theater.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteTheater(int id) {
        String sql = "DELETE FROM theaters WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
