package ua.foxminded.stock_exchange.util;

import ua.foxminded.stock_exchange.config.AppConfig;

public class DoubleUtil {

    private static final String PATTERN = AppConfig.getDoubleFormatPattern();

    private DoubleUtil() {
    }

    public static String format(Double value) {
        return String.format(PATTERN, value);
    }
}
