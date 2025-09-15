package oop;

import java.util.InputMismatchException;

public class Staff extends Login {
    private static final String[] USERNAMES = {"Ho Jia Ming", "Staff"};
    private static final String[] PASSWORDS = {"ming", "Staff123"};
    private MainMenu mainMenu;
    private Manager manager;

    public Staff(String username, String password, MainMenu mainMenu, Manager manager) {
        super(username, password, "Staff");
        this.mainMenu = mainMenu;
        this.manager = manager;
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
        System.out.println("\nStaff logged out successfully.");
    }

    @Override
    public void displayMainMenu() {
        staffMainMenu();
    }

    public static Staff authenticate(String inputUsername, String inputPassword, MainMenu mainMenu, Manager manager) {
        for (int i = 0; i < USERNAMES.length; i++) {
            if (USERNAMES[i].equals(inputUsername) && PASSWORDS[i].equals(inputPassword)) {
                return new Staff(inputUsername, inputPassword, mainMenu, manager);
            }
        }
        return null;
    }

    public void staffMainMenu() {
        System.out.println("\n=== Staff Dashboard ===");
        System.out.println("Logged in as: " + username + " (Staff)");
        
        while (true) {
            System.out.println("\n0. Logout");
            System.out.println("1. Guest Management");
            System.out.println("2. Room Management");
            System.out.println("3. Booking Management");
            System.out.println("4. Booking History");
            System.out.print("Enter your choice: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 0:
                        logout();
                        mainMenu.positionOption();
                        return;
                    case 1:
                        manager.guestManagement();
                        break;
                    case 2:
                        manager.roomManagement();
                        break;
                    case 3:
                        manager.bookingManagement();
                        break;
                    case 4:
                        mainMenu.viewAllBookings();
                        break;
                    default:
                        System.out.println("Invalid option. Please choose 0-4.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }
}