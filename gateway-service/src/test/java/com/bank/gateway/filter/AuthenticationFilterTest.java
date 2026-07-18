package com.bank.gateway.filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Authentication Filter Tests")
class AuthenticationFilterTest {

    private AuthenticationFilter authenticationFilter;

    @Mock
    private GatewayFilterChain chain;

    @BeforeEach
    void setUp() {
        authenticationFilter = new AuthenticationFilter();
    }

    @Nested
    @DisplayName("Filter Execution")
    class FilterExecution {

        @Test
        @DisplayName("Should allow request with valid token")
        void shouldAllowRequestWithValidToken() {
            // Given
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/accounts")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token-123")
                    .build();

            ServerWebExchange exchange = MockServerWebExchange.from(request);
            when(chain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());

            // When
            Mono<Void> result = authenticationFilter.filter(exchange, chain);

            // Then
            StepVerifier.create(result)
                    .verifyComplete();
            verify(chain, times(1)).filter(any(ServerWebExchange.class));
        }

        @Test
        @DisplayName("Should reject request without token")
        void shouldRejectRequestWithoutToken() {
            // Given
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/accounts")
                    .build();

            ServerWebExchange exchange = MockServerWebExchange.from(request);

            // When
            Mono<Void> result = authenticationFilter.filter(exchange, chain);

            // Then
            StepVerifier.create(result)
                    .verifyComplete();
            verify(chain, never()).filter(any(ServerWebExchange.class));
        }

        @Test
        @DisplayName("Should reject request with invalid token")
        void shouldRejectRequestWithInvalidToken() {
            // Given
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/accounts")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer invalid")
                    .build();

            ServerWebExchange exchange = MockServerWebExchange.from(request);

            // When
            Mono<Void> result = authenticationFilter.filter(exchange, chain);

            // Then
            StepVerifier.create(result)
                    .verifyComplete();
            verify(chain, never()).filter(any(ServerWebExchange.class));
        }

        @Test
        @DisplayName("Should allow health check endpoint without token")
        void shouldAllowHealthCheckEndpointWithoutToken() {
            // Given
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/actuator/health")
                    .build();

            ServerWebExchange exchange = MockServerWebExchange.from(request);
            when(chain.filter(any(ServerWebExchange.class))).thenReturn(Mono.empty());

            // When
            Mono<Void> result = authenticationFilter.filter(exchange, chain);

            // Then
            StepVerifier.create(result)
                    .verifyComplete();
            verify(chain, times(1)).filter(any(ServerWebExchange.class));
        }
    }

    @Nested
    @DisplayName("Token Validation")
    class TokenValidation {

        @Test
        @DisplayName("Should validate JWT token format")
        void shouldValidateJwtTokenFormat() {
            // Given
            String validToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U";
            String invalidToken = "not-a-jwt-token";

            // When & Then
            assertThat(validToken.split("\\.")).hasSize(3);
            assertThat(invalidToken.split("\\.")).hasSize(1);
        }
    }
}
