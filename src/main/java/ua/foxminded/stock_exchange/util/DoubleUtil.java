package ua.foxminded.stock_exchange.util;

import ua.foxminded.stock_exchange.config.AppConfig;

public class DoubleUtil {

    private DoubleUtil() {
    }

    public static String format(Double value) {
        return String.format(AppConfig.getDoubleFormatPattern(), value);
    }
}
