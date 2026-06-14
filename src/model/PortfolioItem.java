package model;

import java.io.Serializable;

public class PortfolioItem implements Serializable {

    private Stock stock;
    private int quantity;

    public PortfolioItem(
            Stock stock,
            int quantity
    ) {
        this.stock = stock;
        this.quantity = quantity;
    }

    public Stock getStock() {
        return stock;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(
            int quantity
    ) {
        this.quantity = quantity;
    }

    public double getValue() {
        return quantity *
                stock.getPrice();
    }
}