package ru.sber.currency_rate_provider.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sber.currency_rate_provider.model.CurrencyRateResponse;
import java.util.Random;

@RestController
@RequestMapping("/api/currency")
public class CurrencyRateController {
    private final Random random = new Random();
    private static final double BASE_RATE = 75.0;

    @GetMapping("/rate/usd-rub")
    public CurrencyRateResponse getUsdRubRate() {
        double randomChange = (random.nextDouble() - 0.5) * 2.0;
        double currentRate = BASE_RATE + randomChange;
        
        CurrencyRateResponse response = new CurrencyRateResponse();
        response.setCurrencyPair("USD/RUB");
        response.setRate(currentRate);
        response.setTimestamp(System.currentTimeMillis());
        
        return response;
    }
}