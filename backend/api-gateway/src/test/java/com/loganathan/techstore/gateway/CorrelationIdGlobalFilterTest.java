package com.loganathan.techstore.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

class CorrelationIdGlobalFilterTest {

    @Test
    void addsCorrelationIdWhenMissing() {
        CorrelationIdGlobalFilter filter = new CorrelationIdGlobalFilter();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/products").build());
        AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            forwarded.set(ex);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        String responseHeader = exchange.getResponse().getHeaders()
                .getFirst(CorrelationIdGlobalFilter.HEADER);
        assertThat(responseHeader).isNotBlank();
        assertThat(forwarded.get().getRequest().getHeaders()
                .getFirst(CorrelationIdGlobalFilter.HEADER)).isEqualTo(responseHeader);
    }
}
