package com.currencyarchive.controller;

import com.currencyarchive.model.CurrencyRate;
import com.currencyarchive.repository.CurrencyRateRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
public class CurrencyController {

    private final CurrencyRateRepository repository;

    public CurrencyController(CurrencyRateRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/currencies")
    public List<String> currencies() {
        return repository.findDistinctCurrencies();
    }

    @GetMapping("/rates")
    public List<CurrencyRate> getAll(@RequestParam(required = false) String currency) {
        if (currency != null && !currency.isBlank()) {
            return repository.findByCurrencyOrderByRateDateDesc(currency.toUpperCase());
        }
        return repository.findAll();
    }

    @GetMapping("/rates/{id}")
    public CurrencyRate getOne(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping("/rates")
    @ResponseStatus(HttpStatus.CREATED)
    public CurrencyRate create(@Valid @RequestBody CurrencyRate body) {
        body.setId(null);
        body.setCurrency(body.getCurrency().toUpperCase());
        return repository.save(body);
    }

    @PutMapping("/rates/{id}")
    public CurrencyRate update(@PathVariable Long id, @Valid @RequestBody CurrencyRate body) {
        CurrencyRate existing = repository.findById(id).orElseThrow(() -> notFound(id));
        existing.setCurrency(body.getCurrency().toUpperCase());
        existing.setRate(body.getRate());
        existing.setRateDate(body.getRateDate());
        return repository.save(existing);
    }

    @DeleteMapping("/rates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись " + id + " не найдена");
    }
}
