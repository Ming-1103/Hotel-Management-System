package oop;

import java.util.Scanner;

public class QRPayment extends Payment {
    private static final Scanner scanner = new Scanner(System.in);
    
    public QRPayment(double amount, Guest guest) {
        super(amount, guest);
    }
    
    @Override
    public boolean processPayment() {
        System.out.println("\n=== QR CODE PAYMENT ===");
        generateQRCode();
        System.out.print("Press Enter after payment...");
        scanner.nextLine();
        isPaid = true;
        return true;
    }
    
    public void generateQRCode() {
        System.out.println("\nScan this code with your mobile payment app:");
        System.out.println("+-----------------+");
        System.out.println("|  █ █ █ █ █ █ █  |");
        System.out.println("|  █              █  |");
        System.out.println("|  █     HOTEL    █  |");
        System.out.println("|  █    $" + String.format("%.2f", amount) + "  █  |");
        System.out.println("|  █              █  |");
        System.out.println("|  █ █ █ █ █ █ █  |");
        System.out.println("+-----------------+");
        System.out.println("Transaction ID: " + transactionId);
    }
    
    @Override
    public String getPaymentDetails() {
        return String.format("💰 Amount Paid: $%.2f\n", amount) +
               "📲 Payment Method: QR Code\n";
    }
    
    @Override
    public String getPaymentMethodName() {
        return "QR Code";
    }
}