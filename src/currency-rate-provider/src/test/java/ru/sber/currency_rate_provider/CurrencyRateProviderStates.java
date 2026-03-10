package ru.sber.currency_rate_provider;

import au.com.dius.pact.provider.junitsupport.State;
import org.springframework.stereotype.Component;

@Component
public class CurrencyRateProviderStates {

    @State("USD/RUB rate is available")
    public void usdRubRateIsAvailable() {
        // state for future
        System.out.println("Provider state: USD/RUB rate is available");
    }
}
