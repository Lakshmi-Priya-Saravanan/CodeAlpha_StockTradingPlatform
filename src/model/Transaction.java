package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Transaction
        implements Serializable {

    private String type;
    private String stockSymbol;
    private int quantity;
    private double amount;
    private LocalDateTime dateTime;

    public Transaction(
            String type,
            String stockSymbol,
            int quantity,
            double amount
    ) {

        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.amount = amount;
        this.dateTime =
                LocalDateTime.now();
    }

    public String getType() {
        return type;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }
}