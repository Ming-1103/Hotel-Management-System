package oop;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class PaymentDetails {
    private double totalAmount;
    private String paymentMethod;
    private boolean isPaid;
    private String transactionId;
    private String cardNumber;
    private String expiryDate;
    private String cvv;
    private double cashReceived;
    private double change;

    public PaymentDetails(double totalAmount) {
        this.totalAmount = totalAmount;
        this.isPaid = false;
        this.transactionId = generateTransactionId();
    }

    private String generateTransactionId() {
        Random random = new Random();
        return "TXN" + System.currentTimeMillis() % 10000 + random.nextInt(1000);
    }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { isPaid = paid; }
    public String getTransactionId() { return transactionId; }
    public String getCardNumber() { return cardNumber; }
    public String getExpiryDate() { return expiryDate; }
    public String getCvv() { return cvv; }
    public double getCashReceived() { return cashReceived; }
    public double getChange() { return change; }

    public void setCardDetails(String cardNumber, String expiryDate, String cvv) {
        this.cardNumber = cardNumber;
        this.expiryDate = expiryDate;
        this.cvv = cvv;
    }

    public void setCashDetails(double cashReceived) {
        this.cashReceived = cashReceived;
        this.change = cashReceived - totalAmount;
    }

    public void generateQRCode() {
        System.out.println("\n=== QR CODE PAYMENT ===");
        System.out.println("Scan this code with your mobile payment app:");
        System.out.println("+-----------------+");
        System.out.println("|  █ █ █ █ █ █ █  |");
        System.out.println("|  █              █  |");
        System.out.println("|  █    HOTEL     █  |");
        System.out.println("|  █   $" + String.format("%.2f", totalAmount) + "  █  |");
        System.out.println("|  █              █  |");
        System.out.println("|  █ █ █ █ █ █ █  |");
        System.out.println("+-----------------+");
        System.out.println("Transaction ID: " + transactionId);
    }

    @Override 
    public String toString() {
        return String.format("PaymentDetails[Method: %s, Amount: %.2f, Status: %s]",
            paymentMethod, totalAmount, isPaid ? "Paid" : "Pending");
    }


    public void generateReceipt() {
        System.out.println(this.toString());
    }
    public String getCurrentDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }
}