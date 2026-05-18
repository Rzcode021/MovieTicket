package com.moviebooking.dao;

import com.moviebooking.db.DatabaseConnection;
import com.moviebooking.model.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDao {

    public int createBooking(Booking booking, List<String> selectedSeats) {
        String insertBookingSql = "INSERT INTO bookings (user_id, show_id, total_amount, status) VALUES (?, ?, ?, ?)";
        String insertSeatsSql = "INSERT INTO booking_seats (booking_id, seat_number) VALUES (?, ?)";
        
        Connection conn = DatabaseConnection.getConnection();
        int bookingId = -1;
        try {
            conn.setAutoCommit(false); // Start transaction
            
            try (PreparedStatement stmt = conn.prepareStatement(insertBookingSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, booking.getUserId());
                stmt.setInt(2, booking.getShowId());
                stmt.setDouble(3, booking.getTotalAmount());
                stmt.setString(4, booking.getStatus());
                
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    bookingId = rs.getInt(1);
                }
            }

            if (bookingId != -1) {
                try (PreparedStatement stmt = conn.prepareStatement(insertSeatsSql)) {
                    for (String seat : selectedSeats) {
                        stmt.setInt(1, bookingId);
                        stmt.setString(2, seat);
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }
            }
            
            conn.commit(); 
        } catch (SQLException e) {
            try {
                conn.rollback(); 
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return -1;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return bookingId;
    }

    public List<String> getBookedSeats(int showId) {
        List<String> bookedSeats = new ArrayList<>();
        String sql = "SELECT bs.seat_number FROM booking_seats bs " +
                     "JOIN bookings b ON bs.booking_id = b.id " +
                     "WHERE b.show_id = ? AND b.status = 'CONFIRMED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, showId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                bookedSeats.add(rs.getString("seat_number"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookedSeats;
    }

    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                bookings.add(new Booking(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getInt("show_id"),
                    rs.getDouble("total_amount"),
                    rs.getTimestamp("booking_date"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public boolean cancelBooking(int bookingId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookingId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Object[]> getAllBookingsDetails() {
        List<Object[]> details = new ArrayList<>();
        String sql = "SELECT b.id, u.name AS user_name, m.title AS movie_title, s.show_date, s.show_time, " +
                     "(SELECT GROUP_CONCAT(seat_number SEPARATOR ', ') FROM booking_seats bs WHERE bs.booking_id = b.id) AS seats, " +
                     "b.total_amount, b.status " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.id " +
                     "JOIN shows s ON b.show_id = s.id " +
                     "JOIN movies m ON s.movie_id = m.id " +
                     "ORDER BY b.booking_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                details.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("user_name"),
                    rs.getString("movie_title"),
                    rs.getDate("show_date"),
                    rs.getTime("show_time"),
                    rs.getString("seats"),
                    rs.getDouble("total_amount"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return details;
    }

    public List<Object[]> getMyBookingsDetails(int userId) {
        List<Object[]> details = new ArrayList<>();
        String sql = "SELECT b.id, m.title AS movie_title, s.show_date, s.show_time, " +
                     "(SELECT GROUP_CONCAT(seat_number SEPARATOR ', ') FROM booking_seats bs WHERE bs.booking_id = b.id) AS seats, " +
                     "b.total_amount, b.status " +
                     "FROM bookings b " +
                     "JOIN shows s ON b.show_id = s.id " +
                     "JOIN movies m ON s.movie_id = m.id " +
                     "WHERE b.user_id = ? " +
                     "ORDER BY b.booking_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                details.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("movie_title"),
                    rs.getDate("show_date"),
                    rs.getTime("show_time"),
                    rs.getString("seats"),
                    rs.getDouble("total_amount"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return details;
    }
}
