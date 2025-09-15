package oop;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.Scanner;

public abstract class Payment {
  
    protected Guest guest;
    protected double amount;
    protected boolean isPaid;
    protected String transactionId;
    protected LocalDateTime paymentDate;
    public static final Scanner scanner = new Scanner(System.in);
    
    public Payment(double amount, Guest guest) {
        this.amount = amount;
        this.guest = guest;
        this.isPaid = false;
        this.transactionId = generateTransactionId();
        this.paymentDate = LocalDateTime.now();
    }
     public Guest getGuest() { return guest; } 
    public double getAmount() { return amount; }
    public boolean getIsPaid() { return isPaid; }
    public String getTransactionId() { return transactionId; }
    public LocalDateTime getPaymentDate() { return paymentDate; }

    public void setGuest(Guest guest) {
        this.guest = guest;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setIsPaid(boolean isPaid) {
        this.isPaid = isPaid;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    protected String generateTransactionId() {
        Random random = new Random();
        return "TXN" + System.currentTimeMillis() % 10000 + random.nextInt(1000);
    }
    
    public abstract boolean processPayment();
    public abstract String getPaymentDetails();
    public abstract String getPaymentMethodName();
    
    protected String formatDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return paymentDate.format(formatter);
    }
    public static Payment createAndProcessPayment(double amount, Guest guest) {
        Payment payment = createPayment(amount, guest);
        boolean isPaid = payment.processPayment();

        if (isPaid) {
            System.out.println(payment.toString());
            paymentHistory.savePayment(payment);
            return payment;
        }
        return null;
    }
    
    private static Payment createPayment(double amount, Guest guest) {
        int method = selectPaymentMethod();
        switch (method) {
            case 1: return new CashPayment(amount, guest);
            case 2: return new CardPayment(amount, guest);
            case 3: return new QRPayment(amount, guest);
            default: throw new IllegalArgumentException("Invalid payment method");
        }
    }
    
    private static int selectPaymentMethod() {
        while (true) {
            try {
                System.out.println("\nChoose Payment Method:");
                System.out.println("1. Cash");
                System.out.println("2. Credit Card");
                System.out.println("3. QR Code");
                System.out.print("Enter choice (1-3): ");
                int choice = Integer.parseInt(scanner.nextLine());
                if (choice >= 1 && choice <= 3) return choice;
                System.out.println("❌ Invalid choice! Please enter 1-3.");
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input! Please enter a number.");
            }
        }
    }

    public static PaymentDetails processPayment(double totalAmount, Guest guest) {
        Payment processedPayment = createAndProcessPayment(totalAmount, guest);
        
        if (processedPayment != null && processedPayment.getIsPaid()) {
            PaymentDetails details = new PaymentDetails(totalAmount);
            details.setPaymentMethod(processedPayment.getPaymentMethodName());
            details.setPaid(true);
            
            if (processedPayment instanceof CashPayment) {
                CashPayment cash = (CashPayment) processedPayment;
                details.setCashDetails(cash.getCashReceived());
            } else if (processedPayment instanceof CardPayment) {
                CardPayment card = (CardPayment) processedPayment;
                details.setCardDetails(card.getCardNumber(), card.getExpiryDate(), card.getCvv());
            }
            
            return details;
        }
        return null;
    }
    @Override
    public String toString() {
        StringBuilder receipt = new StringBuilder();
        receipt.append("\n========== PAYMENT RECEIPT ==========\n");
        receipt.append("🏨 HOTEL XYZ\n");
        receipt.append("📅 Date: ").append(formatDateTime()).append("\n");
        receipt.append("📊 Transaction ID: ").append(transactionId).append("\n");
        receipt.append("💳 Payment Method: ").append(getPaymentMethodName()).append("\n");
        receipt.append(getPaymentDetails());
        receipt.append("✅ Payment Status: ").append(isPaid ? "SUCCESS" : "FAILED").append("\n");
        receipt.append("=====================================\n");
        return receipt.toString();
    }
    
}




