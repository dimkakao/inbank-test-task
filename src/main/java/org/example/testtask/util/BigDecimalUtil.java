package org.example.testtask.util;

import java.math.BigDecimal;

public class BigDecimalUtil {

    public static boolean isGreaterThan(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) > 0;
    }

    public static boolean isLessThan(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) < 0;
    }

    public static boolean isEqualTo(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) == 0;
    }

    public static boolean isGreaterThanOrEqualTo(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) >= 0;
    }
}
