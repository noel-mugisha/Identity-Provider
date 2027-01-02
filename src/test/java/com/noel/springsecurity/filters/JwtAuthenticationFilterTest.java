package com.noel.springsecurity.filters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.noel.springsecurity.entities.User;
import com.noel.springsecurity.enums.ERole;
import com.noel.springsecurity.security.CustomUserDetailsService;
import com.noel.springsecurity.security.UserPrincipal;
import com.noel.springsecurity.security.jwt.JwtService;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.HandlerExceptionResolver;

class JwtAuthenticationFilterTest {

    private static final String TEST_SECRET =
            Base64.getEncoder().encodeToString("test-secret-key-must-be-at-least-32-bytes-long!".getBytes());

    private JwtService jwtService;
    private JwtAuthenticationFilter filter;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "accessTokenExpiration", 900_000L);
        ReflectionTestUtils.setField(jwtService, "registrationTokenExpiration", 600_000L);
        ReflectionTestUtils.setField(jwtService, "mfaTokenExpiration", 300_000L);

        user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("jane@example.com");
        user.setRole(ERole.USER);

        CustomUserDetailsService userDetailsService = mock(CustomUserDetailsService.class);
        when(userDetailsService.loadUserById(user.getId())).thenReturn(new UserPrincipal(user));
        filter = new JwtAuthenticationFilter(jwtService, userDetailsService, mock(HandlerExceptionResolver.class));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void sendBearer(String token) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
    }

    @Test
    void accessTokenAuthenticatesTheUser() throws Exception {
        sendBearer(jwtService.generateAccessToken(user));

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
    }

    @Test
    void mfaChallengeTokenDoesNotAuthenticate() throws Exception {
        sendBearer(jwtService.generateMfaChallengeToken(user.getId()));

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void registrationTokenDoesNotAuthenticate() throws Exception {
        sendBearer(jwtService.generateRegistrationToken(user.getEmail()));

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
