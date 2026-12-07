package com.currencyarchive.analytics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

@Component
public class ArchiveClient {

    private static final Logger log = LoggerFactory.getLogger(ArchiveClient.class);

    private final RestClient currencies;
    private final RestClient rates;

    public ArchiveClient(@Value("${services.currency-url}") String currencyUrl,
                         @Value("${services.rates-url}") String ratesUrl) {
        this.currencies = build(currencyUrl);
        this.rates = build(ratesUrl);
    }

    public CurrencyInfo currency(String code) {
        log.info("Запрос в currency-service: {}", code);
        try {
            return call("currency-service", () ->
                    currencies.get().uri("/currencies/{code}", code).retrieve().body(CurrencyInfo.class));
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Валюта " + code + " не найдена");
        }
    }

    public List<Rate> history(String code) {
        log.info("Запрос в rates-service: {}", code);
        return call("rates-service", () -> rates.get().uri("/rates?currency={code}", code)
                .retrieve().body(new ParameterizedTypeReference<List<Rate>>() {}));
    }

    private <T> T call(String service, Supplier<T> request) {
        try {
            return request.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw e;
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, service + " недоступен");
        }
    }

    private static RestClient build(String url) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        return RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }
}
