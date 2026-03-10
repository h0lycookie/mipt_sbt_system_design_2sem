package ru.sber.rate_printer;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;
import ru.sber.rate_printer.model.CurrencyRateResponse;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "currency-rate-provider")
public class RatePrinterConsumerPactTest {

    @Pact(consumer = "rate-printer", provider = "currency-rate-provider")
    public V4Pact createPact(PactDslWithProvider builder) {
        return builder
            .given("USD/RUB rate is available")
            .uponReceiving("request for USD/RUB currency rate")
                .path("/api/currency/rate/usd-rub")
                .method("GET")
            .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringType("currencyPair", "USD/RUB")
                    .numberType("rate", 75.5)
                    .integerType("timestamp", System.currentTimeMillis()))
            .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "createPact")
    void testGetUsdRubRate(MockServer mockServer) {
        RestTemplate restTemplate = new RestTemplateBuilder().build();
        String url = mockServer.getUrl() + "/api/currency/rate/usd-rub";
        
        CurrencyRateResponse response = restTemplate.getForObject(url, CurrencyRateResponse.class);
        
        assertNotNull(response);
        assertEquals("USD/RUB", response.getCurrencyPair());
        assertTrue(response.getRate() > 0);
        assertTrue(response.getTimestamp() > 0);
    }
}