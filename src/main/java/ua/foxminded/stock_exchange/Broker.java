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
    private final String name;
    private final StockMarket stockMarket;
    private final List<Stock> stocks = Stocks.getStocksList(0);
    private final List<ExchangeTransaction> transactionHistory = new ArrayList<>();
    Random random = new Random();
    private Double capital;
    private Integer transactions = 0;

    @Autowired
    public Broker(String name, Double capital, StockMarket stockMarket) {
        this.name = name;
        this.capital = capital;
        this.stockMarket = stockMarket;

    }

    @Override
    public void run() {
        log.info("{} started trading", name);

        while (!stockMarket.isCrashed() || !stocks.isEmpty()) {

            ExchangeAction action = random.nextBoolean() ? ExchangeAction.BUY : ExchangeAction.SELL;
            makeTransaction(action);
            try {
                Thread.sleep(random.nextInt(100, 1000));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log.info("Broker {} stopped trading. Total transactions: {}", name, transactions);
    }

    public void makeTransaction(ExchangeAction action) {

        Stock stock = stocks.get(RandomProvider.random().nextInt(0, stocks.size()));

        if (action == ExchangeAction.BUY && capital > 0) {
            stock = stocks.get(random.nextInt(stocks.size()));
            if (stock.getPrice() <= capital) {
                buyStock(stock);
            }
        } else if (action == ExchangeAction.SELL) {
            stock = stocks.get(random.nextInt(stocks.size()));
            sellStock(stock);
        }
        transactionHistory.add(new ExchangeTransaction(action, stock.getName(), stock.getPrice(), LocalDateTime.now()));
        transactions++;
    }

    public void buyStock(Stock stock) {
        log.info("Broker {} bought stock {} at price {}", name, stock.getName(), stock.getPrintablePrice());
        stocks.add(stock);
        capital -= stock.getPrice();
        stock.stockBought();  // Price increases after purchase
    }

    public void sellStock(Stock stock) {
        log.info("Broker {} is selling stock {} at price {}", name, stock.getName(), stock.getPrintablePrice());
        stocks.remove(stock);
        capital += stock.getPrice();
        stock.stockSold();  // Price decreases after sale
    }
}
