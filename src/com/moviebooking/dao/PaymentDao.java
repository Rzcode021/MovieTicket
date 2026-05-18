package com.moviebooking.dao;

import com.moviebooking.db.DatabaseConnection;
import com.moviebooking.model.Payment;

import java.sql.*;

public class PaymentDao {

    public boolean addPayment(Payment payment) {
        String sql = "INSERT INTO payments (booking_id, amount, method, transaction_id, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, payment.getBookingId());
            stmt.setDouble(2, payment.getAmount());
            stmt.setString(3, payment.getMethod());
            stmt.setString(4, payment.getTransactionId());
            stmt.setString(5, payment.getStatus());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
