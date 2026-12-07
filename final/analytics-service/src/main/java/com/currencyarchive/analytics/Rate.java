package com.currencyarchive.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Rate(Long id, String currency, BigDecimal rate, LocalDate rateDate) {
}
