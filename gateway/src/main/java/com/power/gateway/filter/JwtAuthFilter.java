package com.power.gateway.filter;

import com.alibaba.fastjson.JSON;
import com.power.common.api.R;
import com.power.common.api.ResultCode;
import com.power.common.constant.SecurityConstants;
import com.power.common.jwt.JwtProperties;
import com.power.common.jwt.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Token 鉴权过滤器：在网关统一校验 JWT，并把用户信息透传给下游服务。
 */
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private final JwtProperties jwtProperties;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    private final List<String> whitelist;

    public JwtAuthFilter(JwtProperties jwtProperties,
                         @Value("${security.whitelist:/system/auth/login,/system/auth/logout,/actuator/**}") String whitelist) {
        this.jwtProperties = jwtProperties;
        this.whitelist = Arrays.asList(whitelist.split(","));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (isWhitelisted(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(SecurityConstants.AUTH_HEADER);
        if (authHeader == null || !authHeader.startsWith(SecurityConstants.TOKEN_PREFIX)) {
            return writeUnauthorized(exchange);
        }
        String token = authHeader.substring(SecurityConstants.TOKEN_PREFIX.length());

        Claims claims;
        try {
            claims = JwtUtil.parseToken(token, jwtProperties);
        } catch (Exception e) {
            return writeUnauthorized(exchange);
        }

        String username = claims.getSubject();
        Object userIdObj = claims.get("userId");
        String userId = userIdObj == null ? "" : String.valueOf(userIdObj);

        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .header(SecurityConstants.HEADER_USERNAME, username == null ? "" : username)
                .header(SecurityConstants.HEADER_USER_ID, userId)
                .build();

        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private boolean isWhitelisted(String path) {
        for (String pattern : whitelist) {
            if (antPathMatcher.match(pattern.trim(), path)) {
                return true;
            }
        }
        return false;
    }

    private Mono<Void> writeUnauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes = JSON.toJSONString(R.fail(ResultCode.UNAUTHORIZED)).getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
    }

    @Override
    public int getOrder() {
        return -50;
    }
}

