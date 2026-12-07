package com.currencyarchive.analytics;

import java.math.BigDecimal;

public record Conversion(String from, String to, BigDecimal amount, BigDecimal result) {
}
