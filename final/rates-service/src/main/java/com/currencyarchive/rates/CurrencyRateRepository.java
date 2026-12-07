package com.currencyarchive.rates;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {

    List<CurrencyRate> findByCurrencyOrderByRateDateAsc(String currency);

    Optional<CurrencyRate> findByCurrencyAndRateDate(String currency, java.time.LocalDate rateDate);
}
