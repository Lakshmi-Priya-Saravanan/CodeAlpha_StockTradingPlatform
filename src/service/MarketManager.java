package service;

import model.Stock;

import java.util.ArrayList;

public class MarketManager {

    private ArrayList<Stock> stocks =
            new ArrayList<>();

    public MarketManager() {

        stocks.add(
                new Stock(
                        "AAPL",
                        "Apple",
                        180
                )
        );

        stocks.add(
                new Stock(
                        "TSLA",
                        "Tesla",
                        220
                )
        );

        stocks.add(
                new Stock(
                        "GOOGL",
                        "Google",
                        150
                )
        );

        stocks.add(
                new Stock(
                        "AMZN",
                        "Amazon",
                        170
                )
        );

        stocks.add(
                new Stock(
                        "MSFT",
                        "Microsoft",
                        200
                )
        );
    }

    public ArrayList<Stock>
    getStocks() {

        return stocks;
    }
}