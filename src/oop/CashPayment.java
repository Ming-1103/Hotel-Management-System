package oop;

import java.time.LocalDateTime;
import java.util.Scanner;

public class CashPayment extends Payment {
    private double cashReceived;
    private double change;
    private static final Scanner scanner = new Scanner(System.in);
    
    public CashPayment(double amount, Guest guest) {
        super(amount, guest);
    }
    
    @Override
    public boolean processPayment() {
        System.out.println("\n=== CASH PAYMENT ===");
        
        while (true) {
            try {
                System.out.printf("Amount due: $%.2f\n", amount);
                System.out.print("Enter cash amount received: $");
                cashReceived = Double.parseDouble(scanner.nextLine());
                
                if (cashReceived < 0) {
                    System.out.println("❌ Negative amounts not allowed!");
                    continue;
                }
                
                if (cashReceived < amount) {
                    System.out.printf("❌ Insufficient! Need $%.2f more\n", amount - cashReceived);
                    continue;
                }
                
                change = cashReceived - amount;
                isPaid = true;
                System.out.printf("✅ Payment accepted! Change: $%.2f\n", change);
                return true;
                
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input! Please enter a valid number (e.g., 100.50)");
            }
        }
    }
    
    @Override
    public String getPaymentDetails() {
        return String.format("💰 Amount Due: $%.2f\n", amount) +
               String.format("💵 Cash Received: $%.2f\n", cashReceived) +
               String.format("🪙 Change Given: $%.2f\n", change);
    }
    
    @Override
    public String getPaymentMethodName() {
        return "Cash";
    }
    
    public double getCashReceived() { return cashReceived; }

    public void setCashReceived(double cashReceived) {
        this.cashReceived = cashReceived;
    }

    public void setChange(double change) {
        this.change = change;
    }

    public void setGuest(Guest guest) {
        this.guest = guest;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }


  
  
    public  double getChange() { return change; }
}