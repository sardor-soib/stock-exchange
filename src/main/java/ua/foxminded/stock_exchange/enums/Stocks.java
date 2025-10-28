package ua.foxminded.stock_exchange.enums;

import ua.foxminded.stock_exchange.model.Stock;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

public enum Stocks {

    AAPL("Apple Inc.", 235.86),
    MSFT("Microsoft Corporation", 428.15),
    NVDA("NVIDIA Corporation", 141.54),
    AMZN("Amazon.com, Inc.", 208.39),
    GOOGL("Alphabet Inc. (Class A)", 165.15),
    META("Meta Platforms, Inc.", 734.00),
    TSLA("Tesla, Inc.", 448.98),
    BRKB("Berkshire Hathaway Inc. (Class B)", 487.71),
    JPM("JPMorgan Chase & Co.", 294.54),
    WMT("Walmart Inc.", 106.86),
    UNH("UnitedHealth Group Incorporated", 360.45),
    V("Visa Inc.", 345.96),
    MA("Mastercard Incorporated", 573.77),
    XOM("Exxon Mobil Corporation", 115.98),
    PG("Procter & Gamble Company", 151.15),
    JNJ("Johnson & Johnson", 192.47),
    TSM("Taiwan Semiconductor Manufacturing Company Limited", 288.88),
    BAC("Bank of America Corporation", 51.76),
    CSCO("Cisco Systems, Inc.", 70.27),
    INTC("Intel Corporation", 38.16),
    AMD("Advanced Micro Devices, Inc.", 234.99),
    NFLX("Netflix, Inc.", 1113.59),
    DIS("The Walt Disney Company", 113.03),
    PFE("Pfizer Inc.", 24.67),
    KO("The Coca-Cola Company", 69.94),
    PEP("PepsiCo, Inc.", 151.51),
    CMG("Chipotle Mexican Grill, Inc.", 53.78),
    AVGO("Broadcom Inc.", 344.29),
    TPL("Texas Pacific Land Corporation", 1049.43),
    BKNG("Booking Holdings Inc.", 5331.15);

    private final String company;
    private final Double price;

    Stocks(String company, Double price) {
        this.company = company;
        this.price = price;
    }

    public static List<Stock> getStocksList(Integer stockQuantity) {
        return Arrays.stream(Stocks.values())
                .flatMap(stockEnum -> IntStream.range(0, stockQuantity)
                        .mapToObj(i -> new Stock(
                                stockEnum.name(),
                                stockEnum.getCompany(),
                                stockEnum.getPrice()
                        ))).toList();
    }

    public String getCompany() {
        return company;
    }

    public Double getPrice() {
        return price;
    }
}
