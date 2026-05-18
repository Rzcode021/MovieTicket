package com.moviebooking.dao;

import com.moviebooking.db.DatabaseConnection;
import com.moviebooking.model.Show;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ShowDao {

    public boolean addShow(Show show) {
        String sql = "INSERT INTO shows (movie_id, screen_id, show_date, show_time, ticket_price) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, show.getMovieId());
            stmt.setInt(2, show.getScreenId());
            stmt.setDate(3, show.getShowDate());
            stmt.setTime(4, show.getShowTime());
            stmt.setDouble(5, show.getTicketPrice());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Show> getAllShowsByMovie(int movieId) {
        List<Show> shows = new ArrayList<>();
        String sql = "SELECT * FROM shows WHERE movie_id = ? ORDER BY show_date, show_time";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, movieId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                shows.add(new Show(
                    rs.getInt("id"),
                    rs.getInt("movie_id"),
                    rs.getInt("screen_id"),
                    rs.getDate("show_date"),
                    rs.getTime("show_time"),
                    rs.getDouble("ticket_price")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shows;
    }

    public List<Show> getShowsByMovieAndDate(int movieId, Date date) {
        List<Show> shows = new ArrayList<>();
        String sql = "SELECT * FROM shows WHERE movie_id = ? AND show_date = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, movieId);
            stmt.setDate(2, date);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                shows.add(new Show(
                    rs.getInt("id"),
                    rs.getInt("movie_id"),
                    rs.getInt("screen_id"),
                    rs.getDate("show_date"),
                    rs.getTime("show_time"),
                    rs.getDouble("ticket_price")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shows;
    }

    public boolean updateShow(Show show) {
        String sql = "UPDATE shows SET show_date=?, show_time=?, ticket_price=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, show.getShowDate());
            stmt.setTime(2, show.getShowTime());
            stmt.setDouble(3, show.getTicketPrice());
            stmt.setInt(4, show.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteShow(int id) {
        String sql = "DELETE FROM shows WHERE id=?";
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
