package com.moviebooking.utils;

import com.moviebooking.model.Booking;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Show;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class PDFGenerator {

    /**
     * This is a mocked PDF generator.
     * To implement actual PDF generation, include 'itextpdf' dependency 
     * and use Document, PdfWriter, Paragraph classes.
     * For now, it generates a .txt file as a receipt.
     */
    public static boolean generateTicket(Booking booking, Movie movie, Show show, List<String> seats, String txnId) {
        String fileName = "Ticket_Booking_" + booking.getId() + ".txt";
        
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("=========================================\n");
            writer.write("            CINEBOOK TICKET              \n");
            writer.write("=========================================\n\n");
            
            writer.write("Booking ID: #" + booking.getId() + "\n");
            writer.write("Transaction ID: " + txnId + "\n\n");
            
            writer.write("Movie: " + movie.getTitle() + "\n");
            writer.write("Date: " + show.getShowDate() + "\n");
            writer.write("Time: " + show.getShowTime() + "\n");
            writer.write("Screen ID: " + show.getScreenId() + "\n\n");
            
            writer.write("Seats Booked: " + String.join(", ", seats) + "\n");
            writer.write("Total Paid: Rs. " + booking.getTotalAmount() + "\n\n");
            
            writer.write("=========================================\n");
            writer.write("        Thank you for booking!           \n");
            writer.write("=========================================\n");
            
            System.out.println("Ticket generated: " + fileName);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
