package com.currencyarchive.analytics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class AnalyticsController {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsController.class);

    private final ArchiveClient archive;
    private final SummaryCache cache;

    public AnalyticsController(ArchiveClient archive, SummaryCache cache) {
        this.archive = archive;
        this.cache = cache;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "analytics-service");
    }

    @GetMapping("/analytics/summary/{code}")
    public ResponseEntity<Summary> summary(@PathVariable String code) {
        String currency = code.toUpperCase();
        Optional<Summary> cached = cache.get(currency);
        if (cached.isPresent()) {
            log.info("Сводка {} из кэша", currency);
            return ResponseEntity.ok().header("X-Cache", "HIT").body(cached.get());
        }
        Summary summary = calculate(archive.currency(currency), history(currency));
        cache.put(currency, summary);
        log.info("Сводка {} посчитана", currency);
        return ResponseEntity.ok().header("X-Cache", "MISS").body(summary);
    }

    @GetMapping("/analytics/convert")
    public Conversion convert(@RequestParam String from, @RequestParam String to,
                              @RequestParam BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Сумма должна быть больше нуля");
        }
        String source = from.toUpperCase();
        String target = to.toUpperCase();
        BigDecimal result = amount.multiply(latest(source))
                .divide(latest(target), 2, RoundingMode.HALF_UP);
        log.info("Конвертация {} {} -> {}", amount, source, target);
        return new Conversion(source, target, amount, result);
    }

    private BigDecimal latest(String code) {
        if (code.equals("RUB")) {
            return BigDecimal.ONE;
        }
        archive.currency(code);
        List<Rate> history = history(code);
        return history.get(history.size() - 1).rate();
    }

    private List<Rate> history(String code) {
        List<Rate> history = archive.history(code);
        if (history.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Нет курсов по валюте " + code);
        }
        return history;
    }

    private Summary calculate(CurrencyInfo currency, List<Rate> history) {
        List<BigDecimal> values = history.stream().map(Rate::rate).toList();
        BigDecimal min = values.stream().min(BigDecimal::compareTo).orElseThrow();
        BigDecimal max = values.stream().max(BigDecimal::compareTo).orElseThrow();
        BigDecimal average = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(values.size()), 4, RoundingMode.HALF_UP);
        BigDecimal first = values.get(0);
        BigDecimal change = values.get(values.size() - 1).subtract(first);
        BigDecimal percent = change.multiply(BigDecimal.valueOf(100)).divide(first, 2, RoundingMode.HALF_UP);
        return new Summary(currency.code(), currency.name(), values.size(),
                history.get(0).rateDate(), history.get(history.size() - 1).rateDate(),
                min, max, average, change, percent);
    }
}
