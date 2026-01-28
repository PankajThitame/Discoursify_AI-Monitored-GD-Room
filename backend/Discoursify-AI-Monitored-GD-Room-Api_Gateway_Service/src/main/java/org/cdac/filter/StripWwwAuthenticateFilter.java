package org.cdac.filter;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class StripWwwAuthenticateFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            if (exchange.getResponse() != null) {
                exchange.getResponse().getHeaders().remove(HttpHeaders.WWW_AUTHENTICATE);
            }
        }));
    }

    @Override
    public int getOrder() {
        // Run late so other filters can run first
        return Ordered.LOWEST_PRECEDENCE;
    }
}
