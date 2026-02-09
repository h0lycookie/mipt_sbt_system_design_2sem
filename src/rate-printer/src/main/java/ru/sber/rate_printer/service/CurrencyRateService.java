package ru.sber.rate_printer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;
import ru.sber.rate_printer.model.CurrencyRateResponse;

@Service
public class CurrencyRateService {
    private final RestTemplate restTemplate;
    private final String providerUrl;

    public CurrencyRateService(RestTemplateBuilder restTemplateBuilder,
                              @Value("${currency.provider.url}") String providerUrl) {
        this.restTemplate = restTemplateBuilder.build();
        this.providerUrl = providerUrl;
    }

    @Scheduled(fixedDelay = 5000)
    public void fetchAndPrintRate() {
        try {
            CurrencyRateResponse response = restTemplate.getForObject(
                providerUrl + "/api/currency/rate/usd-rub", 
                CurrencyRateResponse.class
            );
            
            if (response != null) {
                System.out.printf("[%tT] Курс %s: %.2f руб.%n",
                    response.getTimestamp(),
                    response.getCurrencyPair(),
                    response.getRate());
            }
        } catch (Exception e) {
            System.err.printf("[%tT] Ошибка получения курса: %s%n", 
                System.currentTimeMillis(), 
                e.getMessage());
        }
    }
}