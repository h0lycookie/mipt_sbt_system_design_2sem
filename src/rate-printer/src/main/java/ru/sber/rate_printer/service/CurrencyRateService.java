package ru.sber.rate_printer.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import ru.sber.rate_printer.discovery.ServiceDiscoveryClient;
import ru.sber.rate_printer.model.CurrencyRateResponse;

@Service
public class CurrencyRateService {

    private final RestTemplate restTemplate;
    private final ServiceDiscoveryClient discoveryClient;

    @Autowired
    public CurrencyRateService(RestTemplate restTemplate, ServiceDiscoveryClient discoveryClient) {
        this.restTemplate = restTemplate;
        this.discoveryClient = discoveryClient;
    }

    @Scheduled(fixedDelay = 5000)
    public void fetchAndPrintRate() {
        try {
            String baseUrl = discoveryClient.getNextInstanceUrl();
            String url = baseUrl + "/api/currency/rate/usd-rub";
            CurrencyRateResponse response = restTemplate.getForObject(url, CurrencyRateResponse.class);

            if (response != null) {
                System.out.printf("[%tT] Курс %s: %.2f руб. (instance: %s)%n",
                        response.getTimestamp(),
                        response.getCurrencyPair(),
                        response.getRate(),
                        baseUrl);
            }
        } catch (Exception e) {
            System.err.printf("[%tT] Ошибка получения курса: %s%n",
                    System.currentTimeMillis(),
                    e.getMessage());
        }
    }
}