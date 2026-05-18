package com.moviebooking.dao;

import com.moviebooking.db.DatabaseConnection;
import com.moviebooking.model.Screen;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScreenDao {

    public boolean addScreen(Screen screen) {
        String sql = "INSERT INTO screens (theater_id, name, total_rows, seats_per_row) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, screen.getTheaterId());
            stmt.setString(2, screen.getName());
            stmt.setInt(3, screen.getTotalRows());
            stmt.setInt(4, screen.getSeatsPerRow());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Screen> getScreensByTheaterId(int theaterId) {
        List<Screen> screens = new ArrayList<>();
        String sql = "SELECT * FROM screens WHERE theater_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, theaterId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                screens.add(new Screen(
                    rs.getInt("id"),
                    rs.getInt("theater_id"),
                    rs.getString("name"),
                    rs.getInt("total_rows"),
                    rs.getInt("seats_per_row")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return screens;
    }

    public boolean updateScreen(Screen screen) {
        String sql = "UPDATE screens SET name=?, total_rows=?, seats_per_row=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, screen.getName());
            stmt.setInt(2, screen.getTotalRows());
            stmt.setInt(3, screen.getSeatsPerRow());
            stmt.setInt(4, screen.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteScreen(int id) {
        String sql = "DELETE FROM screens WHERE id=?";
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
