package com.currencyarchive.repository;

import com.currencyarchive.model.CurrencyRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {

    List<CurrencyRate> findByCurrencyOrderByRateDateDesc(String currency);

    @Query("select distinct r.currency from CurrencyRate r order by r.currency")
    List<String> findDistinctCurrencies();
}
