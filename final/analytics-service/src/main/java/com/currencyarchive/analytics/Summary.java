package com.currencyarchive.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Summary(String currency, String name, int count, LocalDate from, LocalDate to,
                      BigDecimal min, BigDecimal max, BigDecimal average,
                      BigDecimal change, BigDecimal changePercent) {
}
