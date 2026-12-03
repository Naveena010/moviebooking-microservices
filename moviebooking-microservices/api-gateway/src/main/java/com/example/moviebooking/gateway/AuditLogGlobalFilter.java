package com.example.moviebooking.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Map;

/** After each response, sends one audit event to audit-service. Fire-and-forget. */
@Component
public class AuditLogGlobalFilter implements GlobalFilter, Ordered {

    static final String ATTR_USERNAME = "audit.username";
    static final String ATTR_MESSAGE = "audit.message";

    private static final Logger log = LoggerFactory.getLogger(AuditLogGlobalFilter.class);

    private final WebClient webClient;
    private final String internalKey;

    public AuditLogGlobalFilter(@LoadBalanced WebClient.Builder builder,
                                @Value("${internal.key}") String internalKey) {
        this.webClient = builder.baseUrl("http://audit-service").build();
        this.internalKey = internalKey;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (HttpMethod.OPTIONS.equals(exchange.getRequest().getMethod())) {
            return chain.filter(exchange);
        }

        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getPath();

        return chain.filter(exchange).doFinally(signal -> {
            HttpStatusCode statusCode = exchange.getResponse().getStatusCode();
            int status = statusCode != null ? statusCode.value() : 500;

            String username = exchange.getAttributeOrDefault(ATTR_USERNAME, "ANONYMOUS");
            String message = exchange.getAttribute(ATTR_MESSAGE);
            if (message == null) {
                HttpStatus resolved = HttpStatus.resolve(status);
                message = status < 400 ? "Success" : (resolved != null ? resolved.getReasonPhrase() : "Error");
            }

            Map<String, Object> event = Map.of(
                    "username", username,
                    "method", method,
                    "endpoint", path,
                    "status", status,
                    "message", message);

            webClient.post()
                    .uri("/internal/audit")
                    .header("X-Internal-Key", internalKey)
                    .bodyValue(event)
                    .retrieve()
                    .toBodilessEntity()
                    .subscribe(
                            ok -> { },
                            e -> log.warn("Could not send audit event: {}", e.getMessage()));
        });
    }

    @Override
    public int getOrder() {
        return -2;
    }
}