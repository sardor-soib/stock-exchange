package ua.foxminded.stock_exchange.model;

import ua.foxminded.stock_exchange.enums.ExchangeAction;

import java.time.LocalDateTime;

public record ExchangeTransaction(ExchangeAction action, String stockName, Double stockPrice,
                                  LocalDateTime transactionTime) {
}
