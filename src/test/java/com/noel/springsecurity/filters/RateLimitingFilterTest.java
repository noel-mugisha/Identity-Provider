package com.noel.springsecurity.filters;

import static org.mockito.Mockito.*;

import com.noel.springsecurity.services.RateLimitingService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerExceptionResolver;

class RateLimitingFilterTest {

    @Test
    void changingTheForwardedHeaderDoesNotResetTheLimit() throws Exception {
        RateLimitingFilter filter =
                new RateLimitingFilter(new RateLimitingService(), mock(HandlerExceptionResolver.class));
        FilterChain chain = mock(FilterChain.class);

        // Same real client, a different fake IP each time
        for (int i = 0; i < 11; i++) {
            MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/login");
            request.setRemoteAddr("203.0.113.5");
            request.addHeader("X-Forwarded-For", "10.0.0." + i);
            filter.doFilter(request, new MockHttpServletResponse(), chain);
        }

        // Only 10 are allowed through per minute
        verify(chain, times(10)).doFilter(any(), any());
    }
}
