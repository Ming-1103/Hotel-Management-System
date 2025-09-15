package oop;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class BookingHistory {
    private int bookingId;
    private int guestId;
    private int roomId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalPrice;
    private String status; 

    public BookingHistory(int bookingId, int guestId, int roomId, 
                        LocalDate checkInDate, LocalDate checkOutDate,
                        double totalPrice, String status) {
        this.bookingId = bookingId;
        this.guestId = guestId;
        this.roomId = roomId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalPrice = totalPrice;
        this.status = status;
    }
     public String toFileString() {
    return String.format("Booking ID:%d,Guest ID:%d,Room ID:%d,Check In Date:%s,Check Out Date:%s,Total Price:%.2f,Status:%s",
        this.bookingId,
        this.guestId,
        this.roomId,
        this.checkInDate.toString(),
        this.checkOutDate.toString(),
        this.totalPrice,
        this.status);
}


    public int getBookingId() { return bookingId; }
    public int getGuestId() { return guestId; }
    public int getRoomId() { return roomId; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

 public static void saveBookingHistoryToFile(String fileName, ArrayList<BookingHistory> bookings) {
    try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
        for (BookingHistory booking : bookings) {
            writer.println(booking.toFileString()); 
        }
    } catch (IOException e) {
        System.out.println("Error saving booking history: " + e.getMessage());
    }
}
    public static ArrayList<BookingHistory> loadBookingHistoryFromFile(String fileName) {
        ArrayList<BookingHistory> bookings = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    BookingHistory booking = parseBookingHistory(line);
                    if (booking != null) {
                        bookings.add(booking);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("No existing booking history file found. New file will be created.");
        }
        return bookings;
    }

    

  
    private static BookingHistory parseBookingHistory(String line) {
    try {
        String[] parts = line.split(",");
        int bookingId = Integer.parseInt(parts[0].split(":")[1].trim());
        int guestId = Integer.parseInt(parts[1].split(":")[1].trim());
        int roomId = Integer.parseInt(parts[2].split(":")[1].replace(":", "").trim());
        LocalDate checkIn = LocalDate.parse(parts[3].split(":")[1].trim());
        LocalDate checkOut = LocalDate.parse(parts[4].split(":")[1].trim());
        double price = Double.parseDouble(parts[5].split(":")[1].trim());
        String status = parts[6].split(":")[1].trim();
        
        return new BookingHistory(bookingId, guestId, roomId, checkIn, checkOut, price, status);
    } catch (Exception e) {
        System.out.println("Error parsing booking history: " + line);
        return null;
    }
}

    public static int getNextBookingId(ArrayList<BookingHistory> bookings) {
        return bookings.stream().mapToInt(BookingHistory::getBookingId).max().orElse(0) + 1;
    }
}

