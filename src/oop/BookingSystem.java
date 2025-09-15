package oop;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class BookingSystem {
    private int roomId;
    private int floor;
    private String type;
    private double price;
    private String availability;
    private String cleanliness;
    private Guest guest;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;

    public static final String TYPE_SUITE = "Suite";
    public static final String TYPE_DOUBLE = "Double";
    public static final String TYPE_SINGLE = "Single";

    public BookingSystem(int roomId, int floor, String type, double price) {
        this.roomId = roomId;
        this.floor = floor;
        this.type = validateType(type);
        this.price = price;
        this.availability = "available";
        this.cleanliness = "cleaned";
        this.guest = null;
        this.checkInDate = null;
        this.checkOutDate = null;
    }

    private String validateType(String type) {
        if (type.equalsIgnoreCase(TYPE_SUITE) || 
            type.equalsIgnoreCase(TYPE_DOUBLE) || 
            type.equalsIgnoreCase(TYPE_SINGLE)) {
            return type.substring(0, 1).toUpperCase() + type.substring(1).toLowerCase();
        }
        return TYPE_SINGLE;
    }

    public int getRoomId() { return roomId; }
    public int getFloor() { return floor; }
    public String getType() { return type; }
    public double getPrice() { return price; }
    public String getAvailability() { return availability; }
    public String getCleanliness() { return cleanliness; }
    public Guest getGuest() { return guest; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }

    public void setAvailability(String status) {
        if (status.equals("available") || status.equals("unavailable")) {
            this.availability = status;
        }
    }

    public void setCleanliness(String status) {
        if (status.equals("cleaned") || status.equals("unclean")) {
            this.cleanliness = status;
        }
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }


public void assignGuest(Guest guest) {
    if (this.guest != null) {
        this.guest.setBookedRoomId(-1);
    }
    
    this.guest = guest;
    this.availability = (guest == null) ? "available" : "unavailable";
    
    if (guest != null) {
        guest.setBookedRoomId(this.roomId);
    }
}
  

    public void vacateRoom() {
        if (this.guest != null) {
            this.guest.setBookedRoomId(-1);
        }
        this.guest = null;
        this.checkInDate = null;
        this.checkOutDate = null;
        this.availability = "available";
        this.cleanliness = "unclean";
    }

    public void markCleaned() {
        this.cleanliness = "cleaned";
    }

    public boolean isAvailable() {
        return availability.equals("available") && cleanliness.equals("cleaned");
    }

    public void writeRoomToFile(String fileName) {
        try (FileWriter writer = new FileWriter(fileName, true)) {
            writer.write(this.toString() + "\n");
        } catch (IOException e) {
            System.out.println("Error writing room to file: " + e.getMessage());
        }
    }

    public String toString() {
        String guestInfo = guest != null ? 
            String.format(", Guest: %s (ID:%d), Check-In: %s, Check-Out: %s", 
                guest.getName(), guest.getId(), 
                checkInDate != null ? checkInDate.toString() : "N/A",
                checkOutDate != null ? checkOutDate.toString() : "N/A") : 
            ", No Guest";
            
        return String.format("Room ID: %d, Floor: %d, Type: %s, Price: %.2f, Status: %s, Clean: %s%s",
            roomId, floor, type, price, availability, cleanliness, guestInfo);
    }

    public static ArrayList<BookingSystem> readRoomsFromFile(String fileName, ArrayList<Guest> guests) {
        ArrayList<BookingSystem> rooms = new ArrayList<>();
        try {
            File file = new File(fileName);
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String data = scanner.nextLine();
                if (data.trim().isEmpty()) continue;

                if (data.startsWith("Room ID: ")) {
                    try {
                        String[] parts = data.split(", ");
                        int roomId = Integer.parseInt(parts[0].split(": ")[1]);
                        int floor = Integer.parseInt(parts[1].split(": ")[1]);
                        String type = parts[2].split(": ")[1];
                        double price = Double.parseDouble(parts[3].split(": ")[1]);
                        String availability = parts[4].split(": ")[1];
                        String cleanliness = parts[5].split(": ")[1];

                        BookingSystem room = new BookingSystem(roomId, floor, type, price);
                        room.setAvailability(availability);
                        room.setCleanliness(cleanliness);

                        if (parts.length > 6 && parts[6].contains("Guest: ")) {
                            int guestId = Integer.parseInt(parts[6].split("ID:")[1].replace(")", "").trim());
                            for (Guest guest : guests) {
                                if (guest.getId() == guestId) {
                                    room.guest = guest;
                                    guest.setBookedRoomId(roomId);
                                    
                                    if (parts.length > 7 && parts[7].contains("Check-In: ")) {
                                        room.checkInDate = LocalDate.parse(parts[7].split(": ")[1].trim());
                                    }
                                    if (parts.length > 8 && parts[8].contains("Check-Out: ")) {
                                        room.checkOutDate = LocalDate.parse(parts[8].split(": ")[1].trim());
                                    }
                                    break;
                                }
                            }
                        }
                        rooms.add(room);
                    } catch (Exception e) {
                        System.out.println("Error parsing room data: " + data);
                    }
                }
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("Room file not found. New file will be created.");
        }
        return rooms;
    }

    public static void writeAllRoomsToFile(String fileName, ArrayList<BookingSystem> rooms) {
        try (FileWriter writer = new FileWriter(fileName, false)) {
            for (BookingSystem room : rooms) {
                writer.write(room.toString() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error writing rooms to file: " + e.getMessage());
        }
    }

    public static void displayAllRooms(ArrayList<BookingSystem> rooms) {
        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
            return;
        }
        
        System.out.println("\n=== ALL ROOMS ===");
        System.out.printf("%-8s %-6s %-12s %-8s %-12s %-8s %-20s %-12s %-12s\n", 
                       "Room ID", "Floor", "Type", "Price", "Status", "Clean", "Guest", "Check-In", "Check-Out");
        
        for (BookingSystem room : rooms) {
            System.out.printf("%-8d %-6d %-12s $%-7.2f %-12s %-8s %-20s %-12s %-12s\n",
                room.getRoomId(),
                room.getFloor(),
                room.getType(),
                room.getPrice(),
                room.getAvailability(),
                room.getCleanliness(),
                room.getGuest() != null ? 
                    room.getGuest().getName() + " (ID:" + room.getGuest().getId() + ")" : "None",
                room.getCheckInDate() != null ? room.getCheckInDate() : "N/A",
                room.getCheckOutDate() != null ? room.getCheckOutDate() : "N/A");
        }
    }

    public static void displayRoomsByType(ArrayList<BookingSystem> rooms, String type) {
        ArrayList<BookingSystem> filteredRooms = rooms.stream()
            .filter(r -> r.getType().equalsIgnoreCase(type))
            .collect(Collectors.toCollection(ArrayList::new));
            
        if (!filteredRooms.isEmpty()) {
            System.out.println("\n=== " + type.toUpperCase() + " ROOMS ===");
            System.out.printf("%-8s %-6s %-12s %-8s %-12s %-8s %-20s %-12s %-12s\n", 
                           "Room ID", "Floor", "Type", "Price", "Status", "Clean", "Guest", "Check-In", "Check-Out");
            for (BookingSystem room : filteredRooms) {
                System.out.printf("%-8d %-6d %-12s $%-7.2f %-12s %-8s %-20s %-12s %-12s\n",
                    room.getRoomId(),
                    room.getFloor(),
                    room.getType(),
                    room.getPrice(),
                    room.getAvailability(),
                    room.getCleanliness(),
                    room.getGuest() != null ? 
                        room.getGuest().getName() + " (ID:" + room.getGuest().getId() + ")" : "None",
                    room.getCheckInDate() != null ? room.getCheckInDate() : "N/A",
                    room.getCheckOutDate() != null ? room.getCheckOutDate() : "N/A");
            }
        }
    }

    public static void displayAvailableRooms(ArrayList<BookingSystem> rooms) {
        System.out.println("\n=== AVAILABLE ROOMS BY TYPE ===");
        
        displayAvailableRoomsByType(rooms, TYPE_SUITE);
        displayAvailableRoomsByType(rooms, TYPE_DOUBLE);
        displayAvailableRoomsByType(rooms, TYPE_SINGLE);
    }

    private static void displayAvailableRoomsByType(ArrayList<BookingSystem> rooms, String type) {
        ArrayList<BookingSystem> availableRooms = rooms.stream()
            .filter(r -> r.isAvailable() && r.getType().equalsIgnoreCase(type))
            .collect(Collectors.toCollection(ArrayList::new));
            
        if (!availableRooms.isEmpty()) {
            System.out.println("\n" + type.toUpperCase() + " ROOMS:");
            System.out.printf("%-8s %-6s %-12s %-8s\n", "Room ID", "Floor", "Type", "Price");
            for (BookingSystem room : availableRooms) {
                System.out.printf("%-8d %-6d %-12s $%-7.2f\n",
                    room.getRoomId(), room.getFloor(), room.getType(), room.getPrice());
            }
        }
    }

    public static void displayUncleanRooms(ArrayList<BookingSystem> rooms) {
        ArrayList<BookingSystem> uncleanRooms = rooms.stream()
            .filter(r -> r.getCleanliness().equals("unclean"))
            .collect(Collectors.toCollection(ArrayList::new));
            
        if (uncleanRooms.isEmpty()) {
            System.out.println("No unclean rooms found.");
            return;
        }
        
        System.out.println("\n=== UNCLEAN ROOMS ===");
        System.out.printf("%-8s %-6s %-12s %-8s %-12s %-20s\n", 
                         "Room ID", "Floor", "Type", "Price", "Status", "Guest");
        for (BookingSystem room : uncleanRooms) {
            System.out.printf("%-8d %-6d %-12s $%-7.2f %-12s %-20s\n",
                room.getRoomId(),
                room.getFloor(),
                room.getType(),
                room.getPrice(),
                room.getAvailability(),
                room.getGuest() != null ? 
                    room.getGuest().getName() + " (ID:" + room.getGuest().getId() + ")" : "None");
        }
    }

    public static void bookRoom(int guestId, int roomId, LocalDate checkIn, LocalDate checkOut,
                              ArrayList<Guest> guests, ArrayList<BookingSystem> rooms,
                              ArrayList<BookingHistory> bookings, String guestFile, 
                              String roomFile, String bookingFile) {
        Guest guest = findGuestById(guestId, guests);
        BookingSystem room = findRoomById(roomId, rooms);
        
        if (guest == null || room == null) {
            System.out.println("Invalid guest or room ID.");
            return;
        }
        
        if (!room.isAvailable()) {
            System.out.println("Room is not available for booking.");
            return;
        }
        
        if (guest.getBookedRoomId() != -1) {
            System.out.println("Guest already has a room booked.");
            return;
        }
        
        long days = checkIn.until(checkOut).getDays();
        double totalPrice = days * room.getPrice();
        
        int bookingId = BookingHistory.getNextBookingId(bookings);
        BookingHistory booking = new BookingHistory(bookingId, guestId, roomId, 
                                                 checkIn, checkOut, totalPrice, "Active");
        bookings.add(booking);
        
        room.assignGuest(guest);
        
        Guest.writeAllGuestsToFile(guestFile, guests);
        writeAllRoomsToFile(roomFile, rooms);
        BookingHistory.saveBookingHistoryToFile(bookingFile, bookings);
        
        System.out.println("Booking successful! Booking ID: " + bookingId);
        System.out.printf("Total price for %d days: $%.2f\n", days, totalPrice);
    }

    public static void checkOut(int roomId, ArrayList<Guest> guests, 
                              ArrayList<BookingSystem> rooms,
                              ArrayList<BookingHistory> bookings,
                              String guestFile, String roomFile, 
                              String bookingFile) {
        BookingSystem room = findRoomById(roomId, rooms);
        if (room == null || room.getGuest() == null) {
            System.out.println("Room is not currently booked.");
            return;
        }
        
        BookingHistory activeBooking = bookings.stream()
            .filter(b -> b.getRoomId() == roomId && b.getStatus().equals("Active"))
            .findFirst()
            .orElse(null);
        
        if (activeBooking != null) {
            activeBooking.setStatus("Completed");
            BookingHistory.saveBookingHistoryToFile(bookingFile, bookings);
        }
        
        room.vacateRoom();
        Guest.writeAllGuestsToFile(guestFile, guests);
        writeAllRoomsToFile(roomFile, rooms);
        
        System.out.println("Check-out successful.");
    }

    public static Guest findGuestById(int id, ArrayList<Guest> guests) {
        return guests.stream()
            .filter(g -> g.getId() == id)
            .findFirst()
            .orElse(null);
    }
    public void setAvailable(boolean available) {
    this.availability = available ? "available" : "unavailable";
}
public void setGuestId(int guestId) {
    if (guestId == -1) {
        this.guest = null;
        this.availability = "available";
    } else {

        if (this.guest != null && this.guest.getId() == guestId) {
            return;
        }
        throw new IllegalStateException("Guest must be assigned through assignGuest() method");
    }
}

    public static BookingSystem findRoomById(int roomId, ArrayList<BookingSystem> rooms) {
        for (BookingSystem room : rooms) {
            if (room.getRoomId() == roomId) {
                return room;
            }
        }
        return null;
    }
}