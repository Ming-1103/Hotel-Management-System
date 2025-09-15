package oop;

import java.util.Scanner;
import java.util.InputMismatchException;
import java.util.ArrayList;
import java.util.TreeSet;
import java.time.LocalDate;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

public class MainMenu {
    
    protected String currentUserRole;
    protected String currentUsername;
    public Scanner scanner;
    protected String guestFileName;
    protected String roomFileName;
    protected ArrayList<Guest> guests;
    protected ArrayList<BookingSystem> rooms;
    protected String bookingFileName = "booking_history.txt";
    protected ArrayList<BookingHistory> bookings;
    protected paymentHistory paymentHistory;

    public MainMenu() {
        this.scanner = new Scanner(System.in);
        this.guestFileName = "guest_details.txt";
        this.roomFileName = "room_details.txt";
        this.guests = Guest.readGuestDetailsFromFile(guestFileName);
        this.rooms = BookingSystem.readRoomsFromFile(roomFileName, guests);
        this.bookings = new ArrayList<>();
        this.bookings = BookingHistory.loadBookingHistoryFromFile(bookingFileName);
        this.paymentHistory = new paymentHistory();
    }

 public void bookRoomAsGuest() {
    try {
        System.out.println("\n=== AVAILABLE ROOMS ===");
        System.out.printf("%-8s %-12s %-8s %-15s\n", "Room ID", "Type", "Floor", "Price per night");
        rooms.stream()
            .filter(BookingSystem::isAvailable)
            .forEach(room -> System.out.printf("%-8d %-12s %-8d $%-15.2f\n",
                room.getRoomId(), room.getType(), room.getFloor(), room.getPrice()));

        BookingSystem selectedRoom = null;
        while (selectedRoom == null) {
            System.out.print("\nEnter Room ID to book (or 0 to cancel): ");
            String input = scanner.nextLine().trim();
            
            if (input.equals("0")) {
                System.out.println("Booking cancelled.");
                return;
            }

            try {
                int roomId = Integer.parseInt(input);
                selectedRoom = findRoomById(roomId);
                
                if (selectedRoom == null) {
                    System.out.println("Room ID not found. Please try again.");
                } else if (!selectedRoom.isAvailable()) {
                    System.out.println("This room is not available. Please choose another room.");
                    selectedRoom = null;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }

        LocalDate today = LocalDate.now();
        LocalDate checkIn = null;
        LocalDate checkOut = null;

        while (checkIn == null) {
            System.out.print("Enter check-in date (YYYY-MM-DD, today is " + today + "): ");
            String dateInput = scanner.nextLine().trim();
            
            try {
                LocalDate inputDate = LocalDate.parse(dateInput);
                
                if (inputDate.isBefore(today)) {
                    System.out.println("Check-in date cannot be in the past.");
                } else {
                    checkIn = inputDate;
                }
            } catch (Exception e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }

        while (checkOut == null) {
            System.out.print("Enter check-out date (YYYY-MM-DD, minimum " + checkIn.plusDays(1) + "): ");
            String dateInput = scanner.nextLine().trim();
            
            try {
                LocalDate inputDate = LocalDate.parse(dateInput);
                
                if (inputDate.isBefore(checkIn.plusDays(1))) {
                    System.out.println("Check-out must be at least 1 day after check-in.");
                } else {
                    checkOut = inputDate;
                }
            } catch (Exception e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }

        long days = checkIn.until(checkOut).getDays();
        double totalPrice = days * selectedRoom.getPrice();

        System.out.println("\n=== BOOKING SUMMARY ===");
        System.out.println("Room: " + selectedRoom.getType() + " (ID: " + selectedRoom.getRoomId() + ")");
        System.out.println("Price per night: $" + selectedRoom.getPrice());
        System.out.println("Check-in: " + checkIn + " - Check-out: " + checkOut);
        System.out.println("Total nights: " + days);
        System.out.println("Total price: $" + String.format("%.2f", totalPrice));

        System.out.print("\nConfirm booking? (Y/N): ");
        String confirmation = scanner.nextLine().trim().toLowerCase();
        if (!confirmation.equals("y") && !confirmation.equals("yes")) {
            System.out.println("Booking cancelled.");
            return;
        }

        System.out.println("\n=== GUEST DETAILS ===");
        String name = "";
        while (name.trim().isEmpty()) {
            System.out.print("Full name: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Name cannot be empty.");
            }
        }

        String contact = "";
while (true) {
    System.out.print("Contact number (format: XXX-XXXXXXX): ");
    contact = scanner.nextLine().trim();
    if (contact.isEmpty()) {
        System.out.println("Contact number cannot be empty.");
        continue;
    }
    if (!contact.matches("\\d{3}-\\d{7,8}")) {
        System.out.println("Invalid format. Example:(012-3456789).");
        continue;
    }
    break;
}

        Guest guest = Guest.createGuest(name, contact, guestFileName);
        guests.add(guest);

        BookingHistory newBooking = new BookingHistory(
            generateBookingId(),
            guest.getId(),
            selectedRoom.getRoomId(),
            checkIn,
            checkOut,
            totalPrice,
            "Confirmed"
        );

        selectedRoom.assignGuest(guest);
        selectedRoom.setCheckInDate(checkIn);
        selectedRoom.setCheckOutDate(checkOut);
        bookings.add(newBooking);

        Guest.writeAllGuestsToFile(guestFileName, guests);
        BookingSystem.writeAllRoomsToFile(roomFileName, rooms);
        saveBookingHistory();

        System.out.println("\n=== BOOKING CONFIRMED ===");
        System.out.println("Booking ID: " + newBooking.getBookingId());
        System.out.println("Guest: " + guest.getName());
        System.out.println("Room: " + selectedRoom.getType() + " (ID: " + selectedRoom.getRoomId() + ")");
        System.out.println("Dates: " + checkIn + " to " + checkOut + " (" + days + " nights)");
        System.out.println("Total price: $" + String.format("%.2f", totalPrice));
        System.out.println("Thank you for your booking!");

    } catch (Exception e) {
        System.out.println("An error occurred during booking: " + e.getMessage());
        e.printStackTrace();
    }
}

  private  void managerLogin() {
    System.out.println("Enter 0 to back to login menu: ");
    System.out.print("Enter username: ");
    String username = scanner.nextLine();
    if (username.equals("0")) {
        positionOption();
        return;
    }
    System.out.print("Enter password: ");
    String password = scanner.nextLine();
    if (password.equals("0")) {
        positionOption();
        return;
    }

    Manager manager = Manager.authenticate(username, password);  
    if (manager != null) {
        currentUserRole = "Manager";
        currentUsername = username;
        System.out.println("\nManager login successful!");
        manager.managerMainMenu(this);
    } else {
        System.out.println("Invalid username or password.");
        managerLogin();
    }
}

private void staffLogin() {
    System.out.println("Enter 0 to back to login menu: ");
    System.out.print("Enter username: ");
    String username = scanner.nextLine();
    if (username.equals("0")) {
        positionOption();
        return;
    }
    System.out.print("Enter password: ");
    String password = scanner.nextLine();
    if (password.equals("0")) {
        positionOption();
        return;
    }

    Manager tempManager = new Manager(username, password);
    tempManager.mainMenu = this; 
    
    Staff staff = Staff.authenticate(username, password, this, tempManager);
    
    if (staff != null) {
        currentUserRole = "Staff";
        currentUsername = username;
        System.out.println("\nStaff login successful!");
        staff.staffMainMenu();
    } else {
        System.out.println("Invalid username or password.");
        staffLogin(); 
    }
}
    protected int findNextAvailableRoomId(ArrayList<BookingSystem> rooms) {
        TreeSet<Integer> usedIds = new TreeSet<>();
        for (BookingSystem room : rooms) {
            usedIds.add(room.getRoomId());
        }
        int newId = 1;
        for (Integer id : usedIds) {
            if (id == newId) newId++;
            else if (id > newId) break;
        }
        return newId;
    }
 private void guestMenu() {
        System.out.println("\n=== GUEST ACCESS ===");
        while (true) {
            System.out.println("\n0. Back to Main Menu");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. Make Payment");
            System.out.print("Enter your choice: ");
            
            try{
            int option = scanner.nextInt();
            scanner.nextLine();
            
            switch (option) {
                case 0:
                    positionOption();
                    return;
                case 1:
                    BookingSystem.displayAvailableRooms(rooms);
                    break;
                case 2:
                    bookRoomAsGuest();
                    break;
                case 3:
                    processPayment();
                    break;
                default:
                    System.out.println("Invalid option. Choose 1-3.");
             }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }
   public Guest findGuestById(int id) {
        for (Guest guest : guests) {
            if (guest.getId() == id) {
                return guest;
            }
        }
        return null;
    }
public void processPayment() {
    Guest.displayGuestsWithRoomBooked(guestFileName);
    System.out.print("Enter Guest ID for payment (or 0 to cancel): ");
    int guestId = scanner.nextInt();
    scanner.nextLine();
    
    if (guestId == 0) return;
    
    Guest guest = findGuestById(guestId);
    if (guest == null || guest.getBookedRoomId() == -1) {
        System.out.println("Guest paid!!.");
        return;
    }   
    
    BookingSystem room = findRoomById(guest.getBookedRoomId());
    if (room == null) {
        System.out.println("Booked room not found!");
        return;
    }
    
    BookingHistory booking = bookings.stream()
        .filter(b -> b.getGuestId() == guestId && 
                     b.getRoomId() == room.getRoomId() && 
                     b.getStatus().equals("Confirmed"))
        .findFirst()
        .orElse(null);
    
    if (booking == null) {
        System.out.println("No active booking found for this guest and room.");
        return;
    }
    
    long days = booking.getCheckInDate().until(booking.getCheckOutDate()).getDays();
    double totalAmount = days * room.getPrice();
    
    System.out.println("\n=== PAYMENT DETAILS ===");
    System.out.println("Guest: " + guest.getName());
    System.out.println("Room: " + room.getType() + " (ID: " + room.getRoomId() + ")");
    System.out.println("Check-in: " + booking.getCheckInDate());
    System.out.println("Check-out: " + booking.getCheckOutDate());
    System.out.println("Duration: " + days + " nights");
    System.out.printf("Total amount due: $%.2f\n", totalAmount);
    
    System.out.println("\nChoose Payment Method:");
    System.out.println("1. Cash");
    System.out.println("2. Credit Card");
    System.out.println("3. QR Code");
    System.out.print("Enter choice (1-3): ");
    
    int paymentChoice;
    while (true) {
        try {
            paymentChoice = Integer.parseInt(scanner.nextLine());
            if (paymentChoice >= 1 && paymentChoice <= 3) break;
            System.out.println("Invalid choice! Please enter 1-3.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a number.");
        }
    }
    
    Payment payment;
    switch (paymentChoice) {
        case 1:
            payment = new CashPayment(totalAmount, guest);
            break;
        case 2:
            payment = new CardPayment(totalAmount, guest);
            break;
        case 3:
            payment = new QRPayment(totalAmount, guest);
            break;
        default:
            System.out.println("Invalid payment method");
            return;
    }
    
    boolean paymentSuccess = payment.processPayment();
    
    if (paymentSuccess) {
        System.out.println(payment.toString());
        paymentHistory.savePayment(payment);
        
        booking.setStatus("Paid");
        saveBookingHistory();
        
        PaymentDetails details = new PaymentDetails(totalAmount);
        details.setPaymentMethod(payment.getClass().getSimpleName().replace("Payment", ""));
        details.setPaid(true);
        
        if (payment instanceof CashPayment) {
            CashPayment cash = (CashPayment) payment;
            details.setCashDetails(cash.getCashReceived());
        } else if (payment instanceof CardPayment) {
            CardPayment card = (CardPayment) payment;
            details.setCardDetails(card.getCardNumber(), card.getExpiryDate(), card.getCvv());
        }
        
        guest.addPayment(details);
        Guest.writeAllGuestsToFile(guestFileName, guests);
        
        System.out.println("Payment processed successfully!");
    } else {
        System.out.println("Payment failed. Please try again.");
    }
}
    
  private int generateBookingId() {
   

        if (bookings.isEmpty()) {
            return 1;
        }
        int maxId = bookings.stream()
                          .mapToInt(BookingHistory::getBookingId)
                          .max()
                          .orElse(0);
        return maxId + 1;
    }

    public void saveBookingHistory() {
       
        try (PrintWriter writer = new PrintWriter(new FileWriter(bookingFileName))) {
            for (BookingHistory booking : bookings) {
                writer.println(booking.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Error saving booking history: " + e.getMessage());
        }
    }


   public void viewAllBookings() {
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        
        System.out.println("\n=== ALL BOOKINGS ===");
        System.out.printf("%-10s %-8s %-20s %-12s %-12s %-10s %-10s\n", 
                         "Booking ID", "Room", "Guest", "Check-In", "Check-Out", "Price", "Status");
        
        for (BookingHistory booking : bookings) {
            Guest guest = findGuestById(booking.getGuestId());
            System.out.printf("%-10d %-8d %-20s %-12s %-12s $%-9.2f %-10s\n",
                booking.getBookingId(),
                booking.getRoomId(),
                guest != null ? guest.getName() : "Unknown",
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getTotalPrice(),
                booking.getStatus());
        }
    }


    private void logout() {
        currentUserRole = null;
        currentUsername = null;
        System.out.println("\nLogged out successfully.");
        positionOption();
    }
    public BookingSystem findRoomById(int roomId) {
        for (BookingSystem room : rooms) {
            if (room.getRoomId() == roomId) {
                return room;
            }
        }
        System.out.println("Room with ID " + roomId + " not found.");
        return null;
    }

	
 public void positionOption() {
    int choice;
    do {
        System.out.println("\n=== Hotel Management System ===");
        System.out.println("1. Manager Login");
        System.out.println("2. Staff Login");
        System.out.println("3. Guest Access");
        System.out.println("4. Exit");
        System.out.print("Choose an option: ");
        
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input. Please enter a number (1-4).");
            scanner.next(); 
            System.out.print("Choose an option: ");
        }
        
        choice = scanner.nextInt();
        scanner.nextLine();
        
        switch(choice) {
            case 1: managerLogin(); break;
            case 2: staffLogin(); break;
            case 3: guestMenu(); break;
            case 4: System.exit(0);
            default: System.out.println("Invalid option. Choose 1-4.");
        }
    } while (choice < 1 || choice > 4);
}
    protected void viewGuestPaymentHistory() {
        Guest.displayAllGuests(guestFileName);
        System.out.print("Enter Guest ID to view payment history: ");
        int guestId = scanner.nextInt();
        scanner.nextLine();

        Guest guest = findGuestById(guestId);
        if (guest == null) {
            System.out.println("Guest not found.");
            return;
        }

        paymentHistory.displayPaymentHistoryForGuest(guestId);
    }
}