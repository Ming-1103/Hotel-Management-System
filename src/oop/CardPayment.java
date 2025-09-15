package oop;

import java.time.YearMonth;
import java.util.Scanner;

public class CardPayment extends Payment {
    private String cardNumber;
    private String expiryDate;
    private String cvv;
    private static final Scanner scanner = new Scanner(System.in);
    
    public CardPayment(double amount, Guest guest) {
        super(amount, guest);
    }
    
    @Override
    public boolean processPayment() {
        System.out.println("\n=== CREDIT CARD PAYMENT ===");
        
        while (true) {
            System.out.print("Enter 16-digit card number: ");
            cardNumber = scanner.nextLine().replaceAll("\\s+", "");
            if (cardNumber.matches("\\d{16}")) break;
            System.out.println("❌ Invalid! Must be 16 digits (e.g., 4111111111111111)");
        }
        
        while (true) {
            System.out.print("Enter expiry (MM/YY): ");
            expiryDate = scanner.nextLine();
            if (expiryDate.matches("(0[1-9]|1[0-2])/\\d{2}") && !isCardExpired(expiryDate)) break;
            System.out.println("❌ Invalid or expired! Use MM/YY format");
        }
        
        while (true) {
            System.out.print("Enter CVV (3 digits): ");
            cvv = scanner.nextLine();
            if (cvv.matches("\\d{3}")) break;
            System.out.println("❌ Invalid! Must be 3 digits (e.g., 123)");
        }
        
        isPaid = true;
        return true;
    }
    
    private boolean isCardExpired(String expiryDate) {
        String[] parts = expiryDate.split("/");
        int month = Integer.parseInt(parts[0]);
        int year = 2000 + Integer.parseInt(parts[1]);
        return YearMonth.of(year, month).isBefore(YearMonth.now());
    }
    
    @Override
    public String getPaymentDetails() {
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return String.format("💰 Amount Charged: $%.2f\n", amount) +
               "💳 Card Ending: " + lastFour + "\n";
    }
    
    @Override
    public String getPaymentMethodName() {
        return "Credit Card";
    }
    
    public String getCardNumber() { return cardNumber; }
    public String getExpiryDate() { return expiryDate; }
    public String getCvv() { return cvv; }
}