package oop;

import java.io.*;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


public class paymentHistory {
    private static final String FILE_PATH = "payment_history.txt";

    public static void savePayment(Payment payment) {
        try (FileWriter writer = new FileWriter(FILE_PATH, true)) {
            writer.write(paymentToFileString(payment) + "\n");
        } catch (IOException e) {
            System.out.println("❌ Failed to write to payment history file: " + e.getMessage());
        }
    }

    public static String paymentToFileString(Payment payment) {
        StringBuilder sb = new StringBuilder();
        sb.append("GuestID:").append(payment.getGuest().getId()).append(",");
            sb.append("TransactionID:").append(payment.getTransactionId()).append(",");
        sb.append("Date:").append(payment.getPaymentDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append(",");
        sb.append("Amount:").append(payment.getAmount()).append(",");
        sb.append("Method:").append(payment.getClass().getSimpleName().replace("Payment", "")).append(",");
        
     if (payment instanceof CashPayment) {
    CashPayment cash = (CashPayment) payment;
    sb.append("CashReceived:").append(cash.getCashReceived()).append(",");
    sb.append("Change:").append(cash.getChange()); 
} else if (payment instanceof CardPayment) {
           CardPayment card = (CardPayment) payment;
            sb.append("CardLast4:").append(card.getCardNumber().substring(card.getCardNumber().length() - 4));
        } else if (payment instanceof QRPayment) {
            sb.append("QRPayment:true");
        }
            
        return sb.toString();
    }

    public static List<String> getPaymentHistoryForGuest(int guestId) {
        try {
            if (!Files.exists(Paths.get(FILE_PATH))) {
                return Collections.emptyList();
            }
            
            return Files.lines(Paths.get(FILE_PATH))
                .filter(line -> line.contains("GuestID:" + guestId))
                .collect(Collectors.toList());
        } catch (IOException e) {
            System.out.println("Error reading payment history: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public static void displayPaymentHistoryForGuest(int guestId) {
        List<String> payments = getPaymentHistoryForGuest(guestId);
        
        if (payments.isEmpty()) {
            System.out.println("No payment history found for guest ID: " + guestId);
            return;
        }
        
        System.out.println("\n=== PAYMENT HISTORY FOR GUEST " + guestId + " ===");
        System.out.printf("%-15s %-20s %-10s %-15s %-15s\n", 
                         "Transaction ID", "Date", "Amount", "Method", "Details");
        
        for (String payment : payments) {
            String[] parts = payment.split(",");
            String transactionId = parts[1].split(":")[1];
            String date = parts[2].split(":")[1];
            String amount = parts[3].split(":")[1];
            String method = parts[4].split(":")[1];
            String details = "";
            
            if (method.equals("Cash")) {
                details = "Cash: " + parts[5].split(":")[1] + ", Change: " + parts[6].split(":")[1];
            } else if (method.equals("Card")) {
                details = "Card ending: " + parts[5].split(":")[1];
            } else if (method.equals("QR")) {
                details = "QR Code Payment";
            }
            
            System.out.printf("%-15s %-20s %-10s %-15s %-15s\n",
                transactionId,
                date,
                "$" + amount,
                method,
                details);
        }
    }
}