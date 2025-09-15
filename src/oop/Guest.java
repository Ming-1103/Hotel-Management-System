package oop;

import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.TreeSet;

public class Guest {
    private int id;
    private String name;
    private String contact;
    private int bookedRoomId;
    private ArrayList<PaymentDetails> paymentHistory;
  private static String bookingHistoryFileName = "bookings.txt"; 
  
    private Guest(int id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.bookedRoomId = -1;
        this.paymentHistory = new ArrayList<>();
    }

    public static Guest createGuest(String name, String contact, String fileName) {
        ArrayList<Guest> guests = readGuestDetailsFromFile(fileName);
        int newId = findNextAvailableId(guests);
        return new Guest(newId, name, contact);
    }

    private static int findNextAvailableId(ArrayList<Guest> guests) {
        TreeSet<Integer> usedIds = new TreeSet<>();
        for (Guest guest : guests) {
            usedIds.add(guest.getId());
        }
        
        int newId = 1;
        for (Integer id : usedIds) {
            if (id == newId) newId++;
            else if (id > newId) break;
        }
        return newId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public int getBookedRoomId() { return bookedRoomId; }
    public ArrayList<PaymentDetails> getPaymentHistory() { return paymentHistory; }
    
    public void setName(String name) { this.name = name; }
    public void setContact(String contact) { this.contact = contact; }
    public void setBookedRoomId(int roomId) { this.bookedRoomId = roomId; }
      public static void setBookingHistoryFileName(String fileName) {
        bookingHistoryFileName = fileName;
    }
    public void addPayment(PaymentDetails payment) {
    if (payment != null && payment.isPaid()) {
        this.paymentHistory.add(payment);
        System.out.println("Payment of $" + payment.getTotalAmount() + 
                         " via " + payment.getPaymentMethod() + " processed successfully.");
        payment.generateReceipt();
    }
}

    public void writeGuestDetailsToFile(String fileName) {
    try (FileWriter writer = new FileWriter(fileName, true)) {
        String roomInfo = (bookedRoomId != -1) ? 
            ", Booked Room: " + bookedRoomId : ", No Room Booked";
        String paymentInfo = paymentHistory.isEmpty() ? 
            ", No Payments" : ", Payments: " + paymentHistoryToString();
        writer.write("Guest ID: " + id + 
                    ", Name: " + name + 
                    ", Contact: " + contact + 
                    roomInfo + 
                    paymentInfo + "\n");
    } catch (IOException e) {
        System.out.println("Error writing guest to file: " + e.getMessage());
    }
}
    
    private String paymentHistoryToString() {
    StringBuilder sb = new StringBuilder();
    for (PaymentDetails payment : paymentHistory) {
        sb.append(String.format("[%.2f|%s|%s];", 
            payment.getTotalAmount(),
            payment.getPaymentMethod(),
            payment.getCurrentDateTime()));
    }
    return sb.toString();
}

    public static ArrayList<Guest> readGuestDetailsFromFile(String fileName) {
    ArrayList<Guest> guests = new ArrayList<>();
    try {
        File file = new File(fileName);
        Scanner scanner = new Scanner(file);
        while (scanner.hasNextLine()) {
            String data = scanner.nextLine().trim();
            if (data.isEmpty()) continue;

            if (data.startsWith("Guest ID: ")) {
                try {
                    String[] parts = data.split(", ");
                    int id = Integer.parseInt(parts[0].split(": ")[1].trim());
                    String name = parts[1].split(": ")[1].trim();
                    String contact = parts[2].split(": ")[1].trim();
                    
                    Guest guest = new Guest(id, name, contact);
                    
                    if (parts.length > 3 && parts[3].contains("Booked Room: ")) {
                        guest.setBookedRoomId(Integer.parseInt(parts[3].split(": ")[1].trim()));
                    }
                    
                    if (parts.length > 4) {
                        if (parts[4].contains("No Payments")) {
                        } 
                        else if (parts[4].contains("Payments: ")) {
                            String paymentsStr = parts[4].split(": ")[1].trim();
                            if (!paymentsStr.equals("0") && !paymentsStr.equals("1")) {
                                String[] payments = paymentsStr.split(";");
                                for (String payment : payments) {
                                    if (!payment.isEmpty()) {
                                        String[] paymentParts = payment.replace("[", "")
                                                .replace("]", "")
                                                .split("\\|");
                                        double amount = Double.parseDouble(paymentParts[0]);
                                        String method = paymentParts[1];
                                        PaymentDetails pd = new PaymentDetails(amount);
                                        pd.setPaymentMethod(method);
                                        pd.setPaid(true);
                                        guest.getPaymentHistory().add(pd);
                                    }
                                }
                            }
                        }
                    }
                    guests.add(guest);
                } catch (Exception e) {
                    System.err.println("Error parsing guest data: " + data);
                }
            }
        }
        scanner.close();
    } catch (FileNotFoundException e) {
        System.out.println("Guest file not found. New file will be created.");
    }
    return guests;
}

    public static void writeAllGuestsToFile(String fileName, ArrayList<Guest> guests) {
        try (FileWriter writer = new FileWriter(fileName, false)) {
            for (Guest guest : guests) {
                String roomInfo = (guest.getBookedRoomId() != -1) ? 
                    ", Booked Room: " + guest.getBookedRoomId() : ", No Room Booked";
                String paymentInfo = guest.getPaymentHistory().isEmpty() ? 
                    ", No Payments" : ", Payments: " + guest.getPaymentHistory().size();
                writer.write("Guest ID: " + guest.getId() + 
                            ", Name: " + guest.getName() + 
                            ", Contact: " + guest.getContact() + 
                            roomInfo + 
                            paymentInfo + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error writing guests to file: " + e.getMessage());
        }
    }

    public static void editGuest(String fileName) {
        ArrayList<Guest> guests = readGuestDetailsFromFile(fileName);
        if (guests.isEmpty()) return;

        displayAllGuests(fileName);
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter Guest ID to edit: ");
        int idToEdit = scanner.nextInt();
        scanner.nextLine();

        for (Guest guest : guests) {
            if (guest.getId() == idToEdit) {
                System.out.print("Enter new Name: ");
                String newName = scanner.nextLine();
                if (!newName.isEmpty()) guest.setName(newName);

                System.out.print("Enter new Contact: ");
                String newContact = scanner.nextLine();
                if (!newContact.isEmpty()) guest.setContact(newContact);

                writeAllGuestsToFile(fileName, guests);
                return;
            }
        }
        System.out.println("Guest not found.");
    }

    public static void removeGuest(String fileName) {
        ArrayList<Guest> guests = readGuestDetailsFromFile(fileName);
        if (guests.isEmpty()) 
            
            return ;
        
        
          System.out.println("No Guest Currently!!.");
        displayAllGuests(fileName);
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter Guest ID to remove: ");
        int idToRemove = scanner.nextInt();
        scanner.nextLine();

        if (guests.removeIf(guest -> guest.getId() == idToRemove)) {
            writeAllGuestsToFile(fileName, guests);
        } else {
            System.out.println("Guest not found.");
        }
    }

public static void displayAllGuests(String fileName) {
    ArrayList<Guest> guests = readGuestDetailsFromFile(fileName);
    if (guests.isEmpty()) {
        System.out.println("No guests found.");
        return;
    }
    System.out.println("\n=== GUEST LIST ===");
    System.out.printf("%-6s %-20s %-15s %-12s\n", "ID", "Name", "Contact", "Room Booked(ID)");
    for (Guest guest : guests) {
        System.out.printf("%-6d %-20s %-15s %-12s\n",guest.getId(), guest.getName(),guest.getContact(),guest.getBookedRoomId() != -1 ? guest.getBookedRoomId() : "None");
    }
}
 public static void displayGuestsWithRoomBooked(String fileName) {
        ArrayList<Guest> guests = readGuestDetailsFromFile(fileName);
        ArrayList<BookingHistory> bookings = BookingHistory.loadBookingHistoryFromFile(bookingHistoryFileName);
        boolean hasBookedGuests = false;

        System.out.println("\n=== GUESTS WITH ROOM BOOKED ===");
        System.out.printf("%-6s %-20s %-15s %-12s %-15s\n", 
            "ID", "Name", "Contact", "Room ID", "Status");

        for (Guest guest : guests) {
            if (guest.getBookedRoomId() != -1) {
                hasBookedGuests = true;
                String status = "Unknown";
                
                for (BookingHistory booking : bookings) {
                    if (booking.getGuestId() == guest.getId() && 
                        booking.getRoomId() == guest.getBookedRoomId()) {
                        status = booking.getStatus();
                        break; 
                    }
                }
                
                System.out.printf("%-6d %-20s %-15s %-12d %-15s\n",
                    guest.getId(),
                    guest.getName(),
                    guest.getContact(),
                    guest.getBookedRoomId(),    
                    status);
            }
        }

        if (!hasBookedGuests) {
            System.out.println("No guests with booked rooms.");
        }
    }

    public void makePayment(double amount, String paymentMethod) {
        PaymentDetails payment = new PaymentDetails(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaid(true);
        this.paymentHistory.add(payment);
        System.out.println("Payment of $" + amount + " via " + paymentMethod + " processed successfully.");
    }

    public void displayPaymentHistory() {
        if (paymentHistory.isEmpty()) {
            System.out.println("No payment history found for this guest.");
            return;
        }
        System.out.println("\n=== PAYMENT HISTORY FOR GUEST " + id + " ===");
        System.out.printf("%-12s %-15s %-10s %-20s\n", "Amount", "Method", "Status", "Date");
        for (PaymentDetails payment : paymentHistory) {
            System.out.printf("%-12.2f %-15s %-10s %-20s\n",
                payment.getTotalAmount(),
                payment.getPaymentMethod(),
                payment.isPaid() ? "Paid" : "Pending",
                payment.getCurrentDateTime());
        }
    }
}