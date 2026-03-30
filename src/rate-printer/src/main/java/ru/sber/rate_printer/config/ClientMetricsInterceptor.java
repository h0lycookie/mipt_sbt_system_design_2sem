package ru.sber.rate_printer.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class ClientMetricsInterceptor implements ClientHttpRequestInterceptor {
    private final MeterRegistry meterRegistry;

    public ClientMetricsInterceptor(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        long start = System.currentTimeMillis();
        ClientHttpResponse response = execution.execute(request, body);
        long duration = System.currentTimeMillis() - start;
        List<Tag> tags = new ArrayList<>();
        tags.add(Tag.of("method", request.getMethod().name()));
        tags.add(Tag.of("uri", request.getURI().toString()));
        tags.add(Tag.of("status", String.valueOf(response.getRawStatusCode())));
        tags.add(Tag.of("provider", request.getURI().getHost()));
        meterRegistry.timer("http.client.requests", tags).record(duration, java.util.concurrent.TimeUnit.MILLISECONDS);
        return response;
    }
}