package com.currencyarchive.rates;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
public class RateController {

    private static final Logger log = LoggerFactory.getLogger(RateController.class);

    private final CurrencyRateRepository repository;
    private final CurrencyClient currencies;

    public RateController(CurrencyRateRepository repository, CurrencyClient currencies) {
        this.repository = repository;
        this.currencies = currencies;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "rates-service");
    }

    @GetMapping("/rates")
    public List<CurrencyRate> all(@RequestParam(required = false) String currency) {
        log.info("GET /rates currency={}", currency);
        if (currency == null || currency.isBlank()) {
            return repository.findAll();
        }
        return repository.findByCurrencyOrderByRateDateAsc(currency.toUpperCase());
    }

    @GetMapping("/rates/{id}")
    public CurrencyRate one(@PathVariable Long id) {
        log.info("GET /rates/{}", id);
        return find(id);
    }

    @PostMapping("/rates")
    @ResponseStatus(HttpStatus.CREATED)
    public CurrencyRate create(@Valid @RequestBody CurrencyRate body) {
        body.setId(null);
        body.setCurrency(body.getCurrency().toUpperCase());
        currencies.requireExists(body.getCurrency());
        requireFree(body, null);
        log.info("POST /rates {} {} {}", body.getCurrency(), body.getRateDate(), body.getRate());
        return repository.save(body);
    }

    @PutMapping("/rates/{id}")
    public CurrencyRate update(@PathVariable Long id, @Valid @RequestBody CurrencyRate body) {
        CurrencyRate existing = find(id);
        body.setCurrency(body.getCurrency().toUpperCase());
        currencies.requireExists(body.getCurrency());
        requireFree(body, id);
        existing.setCurrency(body.getCurrency());
        existing.setRate(body.getRate());
        existing.setRateDate(body.getRateDate());
        log.info("PUT /rates/{}", id);
        return repository.save(existing);
    }

    @DeleteMapping("/rates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repository.delete(find(id));
        log.info("DELETE /rates/{}", id);
    }

    private void requireFree(CurrencyRate body, Long ownId) {
        repository.findByCurrencyAndRateDate(body.getCurrency(), body.getRateDate())
                .filter(other -> !other.getId().equals(ownId))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Курс " + body.getCurrency() + " на " + body.getRateDate() + " уже есть");
                });
    }

    private CurrencyRate find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись " + id + " не найдена"));
    }
}
