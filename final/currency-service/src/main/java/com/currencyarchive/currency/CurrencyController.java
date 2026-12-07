package com.currencyarchive.currency;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
public class CurrencyController {

    private static final Logger log = LoggerFactory.getLogger(CurrencyController.class);

    private final CurrencyRepository repository;

    public CurrencyController(CurrencyRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "currency-service");
    }

    @GetMapping("/currencies")
    public List<Currency> all() {
        log.info("GET /currencies");
        return repository.findAll(Sort.by("code"));
    }

    @GetMapping("/currencies/{code}")
    public Currency one(@PathVariable String code) {
        log.info("GET /currencies/{}", code);
        return find(code);
    }

    @PostMapping("/currencies")
    @ResponseStatus(HttpStatus.CREATED)
    public Currency create(@Valid @RequestBody Currency body) {
        body.setCode(body.getCode().toUpperCase());
        if (repository.existsById(body.getCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Валюта " + body.getCode() + " уже есть");
        }
        log.info("POST /currencies {}", body.getCode());
        return repository.save(body);
    }

    @PutMapping("/currencies/{code}")
    public Currency rename(@PathVariable String code, @RequestBody Map<String, String> body) {
        String name = body.get("name");
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не указано название");
        }
        Currency currency = find(code);
        currency.setName(name);
        log.info("PUT /currencies/{}", currency.getCode());
        return repository.save(currency);
    }

    private Currency find(String code) {
        return repository.findById(code.toUpperCase()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Валюта " + code + " не найдена"));
    }
}
