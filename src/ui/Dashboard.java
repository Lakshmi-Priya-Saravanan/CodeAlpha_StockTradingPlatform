package ui;

import service.MarketManager;
import service.PortfolioManager;

import javax.swing.Timer;
import java.util.Random;

import javax.swing.*;
import java.awt.*;

import javax.swing.table.DefaultTableModel;

import util.DataManager;

public class Dashboard extends JFrame {

    private MarketManager marketManager;
    private PortfolioManager portfolioManager;

    private final Color PRIMARY =
            new Color(26,35,126);

    private final Color SUCCESS =
            new Color(46,204,113);

    private final Color DANGER =
            new Color(231,76,60);

    private final Color WARNING =
            new Color(241,196,15);

    private final Color CARD =
            Color.WHITE;

    private final Color BACKGROUND =
            new Color(236,240,241);

    private JLabel walletLabel;
    private JLabel portfolioLabel;
    private JLabel assetsLabel;

    private JTable marketTable;
    private JTable portfolioTable;
    private JTable transactionTable;

    private DefaultTableModel marketModel;
    private DefaultTableModel portfolioModel;
    private DefaultTableModel transactionModel;

    private JButton buyButton;
    private JButton sellButton;

    private Timer marketTimer;
    private Random random = new Random();

    private JLabel profitLabel;

    private JButton exportButton;

    private JButton reportButton;

    public Dashboard() {

        marketManager = new MarketManager();
        portfolioManager =
                DataManager.load();

        setTitle("Smart Stock Trading Dashboard");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        getContentPane().setBackground(
                new Color(236,240,241)
        );

        setLayout(new BorderLayout());

        createHeader();
        createDashboardCards();
        createTablesSection();
        createTradingPanel();
        setupActions();

        setVisible(true);
        updateDashboardCards();

        startMarketSimulation();
    }

    private void startMarketSimulation() {

        marketTimer =
                new Timer(
                        3000,
                        e -> updateMarketPrices()
                );

        marketTimer.start();
    }

    private void updateMarketPrices() {


        for(var stock :
                marketManager.getStocks()) {


            double change =
                    (random.nextDouble() * 10) - 5;


            double newPrice =
                    stock.getPrice()
                            + change;


            if(newPrice < 10)
                newPrice = 10;


            stock.setPrice(
                    Math.round(
                            newPrice * 100
                    ) / 100.0
            );
        }


        refreshMarketTable();

    }

    private void refreshMarketTable(){

        marketModel.setRowCount(0);


        for(var stock :
                marketManager.getStocks()){


            marketModel.addRow(
                    new Object[]{

                            stock.getSymbol(),

                            stock.getCompanyName(),

                            stock.getPrice()
                    }
            );
        }
    }

    private void buyStock() {

        int row =
                marketTable.getSelectedRow();

        if(row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a Stock"
            );

            return;
        }

        String quantityInput =
                JOptionPane.showInputDialog(
                        this,
                        "Enter Quantity"
                );

        try {

            int quantity =
                    Integer.parseInt(
                            quantityInput
                    );

            String symbol =
                    marketModel.getValueAt(
                            row,
                            0
                    ).toString();

            var stock =
                    marketManager.getStocks()
                            .get(row);

            boolean success =
                    portfolioManager.buyStock(
                            stock,
                            quantity
                    );

            if(success) {

                refreshPortfolio();
                DataManager.save(
                        portfolioManager
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Stock Purchased Successfully"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Insufficient Balance"
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Quantity"
            );
        }
    }

    private void sellStock() {

        int row =
                portfolioTable.getSelectedRow();

        if(row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select Portfolio Stock"
            );

            return;
        }

        String quantityInput =
                JOptionPane.showInputDialog(
                        this,
                        "Enter Quantity To Sell"
                );

        try {

            int quantity =
                    Integer.parseInt(
                            quantityInput
                    );

            String symbol =
                    portfolioModel
                            .getValueAt(
                                    row,
                                    0
                            )
                            .toString();

            boolean success =
                    portfolioManager.sellStock(
                            symbol,
                            quantity
                    );

            if(success) {

                refreshPortfolio();
                DataManager.save(
                        portfolioManager
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Stock Sold Successfully"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Cannot Sell Stock"
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Quantity"
            );
        }
    }



    private void refreshTransactions() {

        transactionModel.setRowCount(0);

        for(var t :
                portfolioManager
                        .getTransactions()) {

            transactionModel.addRow(
                    new Object[]{
                            t.getType(),
                            t.getStockSymbol(),
                            t.getQuantity(),
                            t.getAmount()
                    }
            );
        }
    }

    private void updateDashboardCards() {

        double wallet =
                portfolioManager
                        .getWalletBalance();

        double portfolio =
                portfolioManager
                        .getPortfolioValue();

        double assets =
                portfolioManager
                        .getTotalAssets();

        double profit =
                portfolioManager
                        .getTotalAssets()
                        - 100000;

        walletLabel.setText(
                "<html><center>Wallet<br><br>₹"
                        + String.format(
                        "%.2f",
                        wallet
                )
                        + "</center></html>"
        );

        portfolioLabel.setText(
                "<html><center>Portfolio<br><br>₹"
                        + String.format(
                        "%.2f",
                        portfolio
                )
                        + "</center></html>"
        );

        profitLabel.setText(

                "<html><center>Profit/Loss<br><br>₹"
                        +
                        String.format(
                                "%.2f",
                                profit
                        )
                        +
                        "</center></html>"

        );

        assetsLabel.setText(
                "<html><center>Total Assets<br><br>₹"
                        + String.format(
                        "%.2f",
                        assets
                )
                        + "</center></html>"
        );
    }

    private void setupActions() {

        buyButton.addActionListener(
                e -> buyStock()
        );

        sellButton.addActionListener(
                e -> sellStock()
        );

        exportButton.addActionListener(
                e -> exportCSV()
        );

        reportButton.addActionListener(
                e -> showReport()
        );
    }

    private void showReport(){


        String report =

                """
                ========= PORTFOLIO REPORT =========
    
    
                Wallet Balance:
                ₹%s
    
    
                Portfolio Value:
                ₹%s
    
    
                Total Assets:
                ₹%s
    
    
                Transactions:
                %s
    
    
                ====================================
                """
                        .formatted(

                                portfolioManager
                                        .getWalletBalance(),

                                portfolioManager
                                        .getPortfolioValue(),

                                portfolioManager
                                        .getTotalAssets(),

                                portfolioManager
                                        .getTransactions()
                                        .size()

                        );


        JOptionPane.showMessageDialog(
                this,
                report,
                "Portfolio Report",
                JOptionPane.INFORMATION_MESSAGE
        );

    }

    private void exportCSV(){

        try{

            java.io.PrintWriter writer =
                    new java.io.PrintWriter(
                            "Portfolio_Report.csv"
                    );


            writer.println(
                    "Stock,Quantity,Value"
            );


            for(var item :
                    portfolioManager.getPortfolio()){


                writer.println(

                        item.getStock()
                                .getSymbol()
                                + ","
                                +
                                item.getQuantity()
                                + ","
                                +
                                item.getValue()

                );

            }


            writer.close();


            JOptionPane.showMessageDialog(
                    this,
                    "CSV Exported Successfully"
            );


        }catch(Exception e){

            JOptionPane.showMessageDialog(
                    this,
                    "Export Failed"
            );
        }

    }

    private void createHeader() {

        JPanel header =
                new JPanel();

        header.setBackground(PRIMARY);

        JLabel title =
                new JLabel(
                        "📈 Smart Stock Trading Dashboard"
                );

        title.setForeground(Color.WHITE);

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        24
                )
        );

        header.add(title);

        add(
                header,
                BorderLayout.NORTH
        );
    }

    private void createDashboardCards() {

        JPanel cardPanel =
                new JPanel(
                        new GridLayout(
                                1,
                                4,
                                15,
                                15
                        )
                );

        walletLabel =
                createCard(
                        "Wallet",
                        "₹100000",
                        SUCCESS
                );

        portfolioLabel =
                createCard(
                        "Portfolio",
                        "₹0",
                        PRIMARY
                );

        profitLabel =
                createCard(
                        "Profit/Loss",
                        "₹0",
                        DANGER
                );

        assetsLabel =
                createCard(
                        "Total Assets",
                        "₹100000",
                        WARNING
                );

        cardPanel.add(walletLabel);
        cardPanel.add(portfolioLabel);
        cardPanel.add(assetsLabel);
        cardPanel.add(profitLabel);

        add(
                cardPanel,
                BorderLayout.CENTER
        );
    }

    private JLabel createCard(
            String title,
            String value,
            Color color
    ) {

        JLabel label =
                new JLabel(
                        "<html><center>"
                                + title
                                + "<br><br>"
                                + value
                                + "</center></html>"
                );

        label.setOpaque(true);

        label.setBackground(color);

        label.setForeground(Color.WHITE);

        label.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        20
                )
        );

        return label;
    }

    private void createMarketTable() {

        String[] columns = {
                "Symbol",
                "Company",
                "Price"
        };

        marketModel =
                new DefaultTableModel(
                        columns,
                        0
                );

        marketTable =
                new JTable(marketModel);

        marketTable.setRowHeight(30);

        for(var stock :
                marketManager.getStocks()) {

            marketModel.addRow(
                    new Object[]{
                            stock.getSymbol(),
                            stock.getCompanyName(),
                            stock.getPrice()
                    }
            );
        }
    }

    private void createPortfolioTable() {

        String[] columns = {
                "Symbol",
                "Quantity",
                "Value"
        };

        portfolioModel =
                new DefaultTableModel(
                        columns,
                        0
                );

        portfolioTable =
                new JTable(
                        portfolioModel
                );

        portfolioTable.setRowHeight(30);
    }

    private void createTransactionTable() {

        String[] columns = {
                "Type",
                "Stock",
                "Quantity",
                "Amount"
        };

        transactionModel =
                new DefaultTableModel(
                        columns,
                        0
                );

        transactionTable =
                new JTable(
                        transactionModel
                );

        transactionTable.setRowHeight(30);
    }

    private void createTablesSection() {

        createMarketTable();
        createPortfolioTable();
        createTransactionTable();

        JPanel tablesPanel =
                new JPanel(
                        new GridLayout(
                                1,
                                3,
                                15,
                                15
                        )
                );

        tablesPanel.add(
                createPanel(
                        "Market Data",
                        marketTable
                )
        );

        tablesPanel.add(
                createPanel(
                        "Portfolio",
                        portfolioTable
                )
        );

        tablesPanel.add(
                createPanel(
                        "Transactions",
                        transactionTable
                )
        );

        add(
                tablesPanel,
                BorderLayout.SOUTH
        );
    }

    private JPanel createPanel(
            String title,
            JTable table
    ) {

        JPanel panel =
                new JPanel(
                        new BorderLayout()
                );

        panel.setBorder(
                BorderFactory
                        .createTitledBorder(
                                title
                        )
        );

        panel.add(
                new JScrollPane(table)
        );

        return panel;
    }

    private void createTradingPanel() {

        JPanel panel = new JPanel();

        buyButton = new JButton("BUY STOCK");
        sellButton = new JButton("SELL STOCK");

        buyButton.setBackground(SUCCESS);
        buyButton.setForeground(Color.WHITE);

        sellButton.setBackground(DANGER);
        sellButton.setForeground(Color.WHITE);

        panel.add(buyButton);
        panel.add(sellButton);

        add(panel, BorderLayout.WEST);

        exportButton =
                new JButton(
                        "EXPORT CSV"
                );

        exportButton.setBackground(
                PRIMARY
        );

        exportButton.setForeground(
                Color.WHITE
        );


        panel.add(exportButton);

        reportButton =
                new JButton(
                        "VIEW REPORT"
                );


        reportButton.setBackground(
                WARNING
        );


        panel.add(reportButton);
    }

    private void refreshPortfolio() {

        portfolioModel.setRowCount(0);

        for(var item :
                portfolioManager
                        .getPortfolio()) {

            portfolioModel.addRow(
                    new Object[]{
                            item.getStock()
                                    .getSymbol(),
                            item.getQuantity(),
                            item.getValue()
                    }
            );
        }

        refreshTransactions();

        updateDashboardCards();
    }
}