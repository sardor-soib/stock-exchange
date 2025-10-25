package ua.foxminded.stock_exchange;

import java.time.LocalDateTime;

public record ExchangeTransaction(ExchangeAction action, String stockName, Double stockPrice,
                                  LocalDateTime transactionTime) {
}
