package com.example.moviebooking.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    static final String H_USER_ID = "X-User-Id";
    static final String H_USER_EMAIL = "X-User-Email";
    static final String H_USER_ROLE = "X-User-Role";
    static final String H_INTERNAL_KEY = "X-Internal-Key";

    private final AntPathMatcher matcher = new AntPathMatcher();
    private final JwtUtil jwtUtil;
    private final String internalKey;

    public AuthenticationFilter(JwtUtil jwtUtil, @Value("${internal.key}") String internalKey) {
        this.jwtUtil = jwtUtil;
        this.internalKey = internalKey;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // 1. Strip identity headers sent by the client (no spoofing) and add the internal key.
        ServerHttpRequest.Builder builder = request.mutate().headers(h -> {
            h.remove(H_USER_ID);
            h.remove(H_USER_EMAIL);
            h.remove(H_USER_ROLE);
            h.set(H_INTERNAL_KEY, internalKey);
        });

        // 2. Public endpoints: pass through without a token.
        if (isPublic(path, method)) {
            return chain.filter(exchange.mutate().request(builder.build()).build());
        }

        // 3. Everything else needs a valid Bearer token.
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return error(exchange, HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
        }

        try {
            Claims claims = jwtUtil.parse(authHeader.substring(7));
            String role = claims.get("role", String.class);
            exchange.getAttributes().put(AuditLogGlobalFilter.ATTR_USERNAME, claims.getSubject());

            if (matcher.match("/api/admin/**", path) && !"ROLE_ADMIN".equals(role)) {
                return error(exchange, HttpStatus.FORBIDDEN, "Admin access required");
            }

            Object userId = claims.get("userId");
            builder.header(H_USER_ID, userId == null ? "" : String.valueOf(((Number) userId).longValue()));
            builder.header(H_USER_EMAIL, claims.getSubject());
            builder.header(H_USER_ROLE, role);

            return chain.filter(exchange.mutate().request(builder.build()).build());
        } catch (JwtException | IllegalArgumentException e) {
            return error(exchange, HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
    }

    private boolean isPublic(String path, HttpMethod method) {
        if (HttpMethod.OPTIONS.equals(method)) return true;
        if (matcher.match("/api/auth/**", path)) return true;
        return HttpMethod.GET.equals(method)
                && (matcher.match("/api/movies/**", path) || matcher.match("/api/shows/**", path));
    }

    private Mono<Void> error(ServerWebExchange exchange, HttpStatus status, String message) {
        exchange.getAttributes().put(AuditLogGlobalFilter.ATTR_MESSAGE, message);
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = "{\"status\":" + status.value() + ",\"message\":\"" + message + "\"}";
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}