package oop;

import java.util.InputMismatchException;
import java.util.ArrayList;

public class Manager extends Login {
    private static final String[] USERNAMES = {"Manager", "DamienKing"};
    private static final String[] PASSWORDS = {"Manager123", "Shiro"};
    public MainMenu mainMenu;

    public Manager(String username, String password) {
        super(username, password, "Manager");
    }

    @Override
    public boolean login(String inputUsername, String inputPassword) {
        for (int i = 0; i < USERNAMES.length; i++) {
            if (USERNAMES[i].equals(inputUsername) && PASSWORDS[i].equals(inputPassword)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void logout() {
        System.out.println("\nManager logged out successfully.");
    }

    @Override
    public void displayMainMenu() {
        managerMainMenu(mainMenu);
    }

    public static Manager authenticate(String inputUsername, String inputPassword) {
        for (int i = 0; i < USERNAMES.length; i++) {
            if (USERNAMES[i].equals(inputUsername) && PASSWORDS[i].equals(inputPassword)) {
                return new Manager(inputUsername, inputPassword);
            }
        }
        return null;
    }



    public void managerMainMenu(MainMenu mainMenu) {
        this.mainMenu = mainMenu;

        System.out.println("\n=== Manager Dashboard ===");
        System.out.println("Logged in as: " + username + " (Manager)");

        while (true) {
            System.out.println("\n0. Logout");
            System.out.println("1. Guest Management");
            System.out.println("2. Room Management");
            System.out.println("3. Booking Management");
            System.out.println("4. Employee Management");
            System.out.println("5. Booking History");
            System.out.print("Enter your choice: ");

            try {
                int choice = mainMenu.scanner.nextInt();
                mainMenu.scanner.nextLine();

                switch (choice) {
                    case 0:
                        logout();
                        mainMenu.positionOption();
                        return;
                    case 1:
                        guestManagement();
                        break;
                    case 2:
                        roomManagement();
                        break;
                    case 3:
                        bookingManagement();
                        break;
                    case 4:
                        Employee_Schedule_System employeeSystem = new Employee_Schedule_System(role, username);
                        employeeSystem.employeeManagement();
                        break;
                    case 5:
                        mainMenu.viewAllBookings();
                        break;
                    default:
                        System.out.println("Invalid option. Please choose 0-5.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                mainMenu.scanner.nextLine();
            }
        }
    }

    public void guestManagement() {
        System.out.println("\n=== Guest Management ===");
        while (true) {
            System.out.println("\n1. Edit Guest");
            System.out.println("2. Remove Guest");
            System.out.println("3. View All Guests");
            System.out.println("4. Back to Main Menu");
            System.out.print("Enter your choice: ");

            int option = scanner.nextInt();
            scanner.nextLine();

            switch (option) {
                case 1:
                    Guest.editGuest(mainMenu.guestFileName);
                    break;
                case 2:
                    Guest.removeGuest(mainMenu.guestFileName);
                    break;
                case 3:
                    Guest.displayAllGuests(mainMenu.guestFileName);
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid option. Please choose 1-4.");
            }
        }
    }

    public void roomManagement() {
        System.out.println("\n=== Room Management ===");
        while (true) {
            System.out.println("\n1. Add New Room");
            System.out.println("2. View All Rooms");
            System.out.println("3. View Available Rooms");
            System.out.println("4. Mark Room as Cleaned");
            System.out.println("5. Back to Main Menu");
            System.out.print("Enter your choice: ");

            int option = scanner.nextInt();
            scanner.nextLine();

            switch (option) {
                case 1:
                    addNewRoom();
                    break;
                case 2:
                    BookingSystem.displayAllRooms(mainMenu.rooms);
                    break;
                case 3:
                    BookingSystem.displayAvailableRooms(mainMenu.rooms);
                    break;
                case 4:
                    markRoomAsCleaned();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid option. Please choose 1-5.");
            }
        }
    }

    private void addNewRoom() {
        int newRoomId = mainMenu.findNextAvailableRoomId(mainMenu.rooms);
        System.out.println("Auto-assigned Room ID: " + newRoomId);
        System.out.print("Enter Floor: ");
        int floor = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter Room Type (Suite/Double/Single): ");
        String type = scanner.nextLine();
        System.out.print("Enter Room Price: ");
        double price = scanner.nextDouble();
        scanner.nextLine();

        BookingSystem newRoom = new BookingSystem(newRoomId, floor, type, price);
        newRoom.writeRoomToFile(mainMenu.roomFileName);
        mainMenu.rooms.add(newRoom);
        System.out.println("Room added successfully!");
    }

    private void markRoomAsCleaned() {
        BookingSystem.displayUncleanRooms(mainMenu.rooms);
        if (!mainMenu.rooms.stream().anyMatch(r -> r.getCleanliness().equals("unclean"))) {
            return;
        }
        System.out.print("Enter Room ID to mark as cleaned: ");
        int cleanRoomId = scanner.nextInt();
        scanner.nextLine();
        boolean found = false;
        for (BookingSystem room : mainMenu.rooms) {
            if (room.getRoomId() == cleanRoomId && room.getCleanliness().equals("unclean")) {
                room.markCleaned();
                found = true;
                break;
            }
        }
        if (found) {
            BookingSystem.writeAllRoomsToFile(mainMenu.roomFileName, mainMenu.rooms);
            System.out.println("Room marked as cleaned.");
        } else {
            System.out.println("Room not found or already cleaned.");
        }
    }

    public void bookingManagement() {
        System.out.println("\n=== Booking Management ===");
        while (true) {
            System.out.println("\n1. Book a Room with Dates");
            System.out.println("2. Check Out with Dates");
            System.out.println("3. View All Bookings");
            System.out.println("4. Process Payment");
            System.out.println("5. View Guest Payment History");
            System.out.println("6. Back to Main Menu");
            System.out.print("Enter your choice: ");

            int option = scanner.nextInt();
            scanner.nextLine();

            switch (option) {
                case 1:
                    mainMenu.bookRoomAsGuest();
                    break;
                case 2:
                    checkOutWithDates();
                    break;
                case 3:
                    mainMenu.viewAllBookings();
                    break;
                case 4:
                    mainMenu.processPayment();
                    break;
                case 5:
                    mainMenu.viewGuestPaymentHistory();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid option. Please choose 1-6.");
            }
        }
    }

 private void checkOutWithDates() {
    BookingSystem.displayAllRooms(mainMenu.rooms);
    
    System.out.print("Enter Room ID to check out: ");
    int roomId = scanner.nextInt();
    scanner.nextLine();

    BookingSystem room = mainMenu.findRoomById(roomId);
    if (room == null) {
        System.out.println("Room not found.");
        return;
    }

    if (room.getGuest() == null) {
        System.out.println("Room is not currently occupied.");
        return;
    }

    Guest guest = room.getGuest();
    
    room.vacateRoom();

    for (BookingHistory booking : mainMenu.bookings) {
        if (booking.getRoomId() == roomId && !booking.getStatus().equals("Completed")) {
            booking.setStatus("Completed");
            break;
        }
    }

    try {
        mainMenu.saveBookingHistory();
        BookingSystem.writeAllRoomsToFile(mainMenu.roomFileName, mainMenu.rooms);
        Guest.writeAllGuestsToFile(mainMenu.guestFileName, mainMenu.guests);
        System.out.println("Check-out completed successfully for Room " + roomId);
    } catch (Exception e) {
        System.out.println("Error during check-out: " + e.getMessage());
    }
}
}
