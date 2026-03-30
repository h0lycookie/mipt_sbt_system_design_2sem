package ru.sber.rate_printer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import ru.sber.rate_printer.discovery.ServiceDiscoveryClient;
import ru.sber.rate_printer.model.CurrencyRateResponse;

@Service
public class CurrencyRateService {
    private static final Logger log = LoggerFactory.getLogger(CurrencyRateService.class);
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
            log.info("Sending request to: {}", url);
            CurrencyRateResponse response = restTemplate.getForObject(url, CurrencyRateResponse.class);
            if (response != null) {
                log.info("Received response: {}", response);
                System.out.printf("[%tT] Exchange rate %s: %.2f руб. (instance: %s)%n",
                        response.getTimestamp(),
                        response.getCurrencyPair(),
                        response.getRate(),
                        baseUrl);
            }
        } catch (Exception e) {
            log.error("Error fetching rate", e);
            System.err.printf("[%tT] Error has occurred while fetching rate: %s%n",
                    System.currentTimeMillis(),
                    e.getMessage());
        }
    }
}
