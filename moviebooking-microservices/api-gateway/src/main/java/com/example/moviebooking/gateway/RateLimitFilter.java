package com.example.moviebooking.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

/** Simple in-memory fixed-window limiter per client IP. For multiple gateway instances use Redis instead. */
@Component
public class RateLimitFilter implements GlobalFilter, Ordered {

    private static final long WINDOW_MS = 60_000;

    private static final class Window {
        long start;
        int count;
        Window(long start) { this.start = start; }
    }

    private final int generalLimit;
    private final int authLimit;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(@Value("${rate-limit.requests-per-minute:120}") int generalLimit,
                           @Value("${rate-limit.auth-requests-per-minute:20}") int authLimit) {
        this.generalLimit = generalLimit;
        this.authLimit = authLimit;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (HttpMethod.OPTIONS.equals(exchange.getRequest().getMethod())) {
            return chain.filter(exchange);
        }

        boolean authPath = exchange.getRequest().getURI().getPath().startsWith("/api/auth/");
        int limit = authPath ? authLimit : generalLimit;
        String key = (authPath ? "auth:" : "api:") + clientIp(exchange);
        long now = System.currentTimeMillis();

        if (windows.size() > 10_000) {
            windows.entrySet().removeIf(e -> now - e.getValue().start > WINDOW_MS);
        }

        Window window = windows.computeIfAbsent(key, k -> new Window(now));
        boolean allowed;
        synchronized (window) {
            if (now - window.start >= WINDOW_MS) {
                window.start = now;
                window.count = 0;
            }
            window.count++;
            allowed = window.count <= limit;
        }

        if (allowed) {
            return chain.filter(exchange);
        }

        exchange.getAttributes().put(AuditLogGlobalFilter.ATTR_MESSAGE, "Too many requests");
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        exchange.getResponse().getHeaders().set("Retry-After", "60");
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = "{\"status\":429,\"message\":\"Too many requests, please slow down\"}";
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private String clientIp(ServerWebExchange exchange) {
        InetSocketAddress addr = exchange.getRequest().getRemoteAddress();
        return (addr != null && addr.getAddress() != null) ? addr.getAddress().getHostAddress() : "unknown";
    }

    @Override
    public int getOrder() {
        return 0; // after audit (-2) and authentication (-1), so 429s are still audited
    }
}