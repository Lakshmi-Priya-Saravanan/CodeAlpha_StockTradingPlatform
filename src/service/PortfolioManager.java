package service;

import model.PortfolioItem;
import model.Stock;
import model.Transaction;

import java.util.ArrayList;

import java.io.Serializable;

public class PortfolioManager implements Serializable{

    private double walletBalance = 100000;

    private ArrayList<PortfolioItem> portfolio =
            new ArrayList<>();

    private ArrayList<Transaction> transactions =
            new ArrayList<>();

    public double getWalletBalance() {
        return walletBalance;
    }

    public ArrayList<PortfolioItem>
    getPortfolio() {
        return portfolio;
    }

    public ArrayList<Transaction>
    getTransactions() {
        return transactions;
    }

    public boolean buyStock(
            Stock stock,
            int quantity
    ) {

        double cost =
                stock.getPrice() * quantity;

        if(cost > walletBalance)
            return false;

        walletBalance -= cost;

        for(PortfolioItem item :
                portfolio) {

            if(item.getStock()
                    .getSymbol()
                    .equals(
                            stock.getSymbol()
                    )) {

                item.setQuantity(
                        item.getQuantity()
                                + quantity
                );

                transactions.add(
                        new Transaction(
                                "BUY",
                                stock.getSymbol(),
                                quantity,
                                cost
                        )
                );

                return true;
            }
        }

        portfolio.add(
                new PortfolioItem(
                        stock,
                        quantity
                )
        );

        transactions.add(
                new Transaction(
                        "BUY",
                        stock.getSymbol(),
                        quantity,
                        cost
                )
        );

        return true;
    }

    public boolean sellStock(
            String symbol,
            int quantity
    ) {

        for(PortfolioItem item :
                portfolio) {

            if(item.getStock()
                    .getSymbol()
                    .equals(symbol)) {

                if(item.getQuantity()
                        < quantity) {

                    return false;
                }

                double amount =
                        quantity *
                                item.getStock()
                                        .getPrice();

                walletBalance += amount;

                item.setQuantity(
                        item.getQuantity()
                                - quantity
                );

                transactions.add(
                        new Transaction(
                                "SELL",
                                symbol,
                                quantity,
                                amount
                        )
                );

                if(item.getQuantity()
                        == 0) {

                    portfolio.remove(item);
                }

                return true;
            }
        }

        return false;
    }

    public double getPortfolioValue() {

        double total = 0;

        for(PortfolioItem item :
                portfolio) {

            total += item.getValue();
        }

        return total;
    }

    public double getTotalAssets() {

        return walletBalance +
                getPortfolioValue();
    }
}