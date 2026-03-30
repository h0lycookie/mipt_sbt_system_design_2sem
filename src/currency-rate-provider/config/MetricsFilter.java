package ru.sber.currency_rate_provider.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class MetricsFilter extends OncePerRequestFilter {
    private final MeterRegistry meterRegistry;

    public MetricsFilter(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String clientIp = request.getRemoteAddr();
        long start = System.currentTimeMillis();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start;
            List<Tag> tags = new ArrayList<>();
            tags.add(Tag.of("client", clientIp));
            tags.add(Tag.of("method", request.getMethod()));
            tags.add(Tag.of("uri", request.getRequestURI()));
            tags.add(Tag.of("status", String.valueOf(response.getStatus())));

            meterRegistry.counter("http.server.requests.total", tags).increment();
            meterRegistry.timer("http.server.requests.duration", tags).record(duration, java.util.concurrent.TimeUnit.MILLISECONDS);
        }
    }
}