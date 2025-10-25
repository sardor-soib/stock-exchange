package ua.foxminded.stock_exchange;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Broker implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(Broker.class);
    private static final Double INITIAL_CAPITAL = 10000.0;
    private final String name;
    private final StockMarket stockMarket;
    private final List<Stock> stocks;
    private final List<ExchangeTransaction> transactionHistory;
    private final Integer allowedTransactions;
    Random random = new Random();
    private Double capital;
    private Integer transactions;

    @Autowired
    public Broker(String name, StockMarket stockMarket, Integer maxTransactions) {
        this.name = name;
        this.stockMarket = stockMarket;
        this.capital = INITIAL_CAPITAL;
        this.stocks = new ArrayList<>();
        this.transactionHistory = new ArrayList<>();
        this.transactions = 0;
        this.allowedTransactions = random.nextInt(maxTransactions) + 1;
    }

    @Override
    public void run() {
        log.info("{} started trading with limit of {} transactions", name, allowedTransactions);

        while (!stockMarket.isCrashed() && transactions < allowedTransactions) {
            // Try to buy if market has stocks and we have capital
            if (!stockMarket.stocks.isEmpty() && capital > 0) {
                Stock stockToBuy = stockMarket.stocks.get(random.nextInt(stockMarket.stocks.size()));
                if (stockToBuy.getPrice() <= capital) {
                    buyStock(stockToBuy);
                }
            }

            // Try to sell if we own stocks
            if (!stocks.isEmpty() && transactions < allowedTransactions) {
                Stock stockToSell = stocks.get(random.nextInt(stocks.size()));
                sellStock(stockToSell);
            }

            // Small delay to prevent tight loop
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        log.info("Broker {} stopped trading. Total transactions: {}/{}", name, transactions, allowedTransactions);
    }

    public void buyStock(Stock stock) {
        double purchasePrice = stock.getPrice();
        stocks.add(stock);
        stockMarket.stocks.remove(stock);
        capital -= purchasePrice;
        stock.updatePriceOnBuy();  // Price increases after purchase
        transactions++;
        transactionHistory.add(new ExchangeTransaction(ExchangeAction.BUY, stock.getName(), purchasePrice, LocalDateTime.now()));
    }

    public void sellStock(Stock stock) {
        double salePrice = stock.getPrice();
        log.info("Broker {} is selling stock {} at price {}", name, stock.getName(), salePrice);
        stocks.remove(stock);
        stockMarket.stocks.add(stock);
        capital += salePrice;
        stock.updatePriceOnSell();  // Price decreases after sale
        log.info("Stock {} price updated to {}", stock.getName(), stock.getPrice());
        transactions++;
        transactionHistory.add(new ExchangeTransaction(ExchangeAction.SELL, stock.getName(), salePrice, LocalDateTime.now()));
    }
}
