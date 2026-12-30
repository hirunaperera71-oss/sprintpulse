package io.sprintpulse.gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

class CorrelationIdFilterTest {
    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    void preservesSafeCorrelationIdAndAddsResponseHeader() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/actuator/health").header("X-Correlation-Id", "test-123"));
        GatewayFilterChain chain = e -> {
            assertThat(e.getRequest().getHeaders().getFirst("X-Correlation-Id")).isEqualTo("test-123");
            return Mono.empty();
        };
        filter.filter(exchange, chain).block();
        assertThat(exchange.getResponse().getHeaders().getFirst("X-Correlation-Id")).isEqualTo("test-123");
    }

    @Test
    void replacesUnsafeCorrelationId() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/").header("X-Correlation-Id", "bad\\r\\nvalue"));
        filter.filter(exchange, e -> Mono.empty()).block();
        String id = exchange.getResponse().getHeaders().getFirst("X-Correlation-Id");
        assertThat(id).isNotBlank().doesNotContain("\\r").doesNotContain("\\n");
    }
}
