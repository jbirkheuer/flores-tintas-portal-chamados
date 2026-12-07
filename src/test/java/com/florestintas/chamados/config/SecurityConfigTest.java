package com.florestintas.chamados.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.annotation.web.configurers.SessionManagementConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;

class SecurityConfigTest {

    @Test
    void deveCriarPasswordEncoderBCryptValido() {
        SecurityConfig config = new SecurityConfig();
        PasswordEncoder encoder = config.passwordEncoder();

        assertNotNull(encoder);
        String hash = encoder.encode("senhaTeste123");
        assertTrue(encoder.matches("senhaTeste123", hash));
        assertEquals(60, hash.length());
    }

    @Test
    @SuppressWarnings("unchecked")
    void deveConstruirSecurityFilterChainEExecutarConfiguracoes() throws Exception {
        SecurityConfig config = new SecurityConfig();

        HttpSecurity http = mock(HttpSecurity.class);
        AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry authRegistry =
                mock(AuthorizeHttpRequestsConfigurer.AuthorizationManagerRequestMatcherRegistry.class);
        AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizedUrl authorizedUrl =
                mock(AuthorizeHttpRequestsConfigurer.AuthorizedUrl.class);
        SessionManagementConfigurer<HttpSecurity> sessionConfig = mock(SessionManagementConfigurer.class);
        SessionManagementConfigurer<HttpSecurity>.SessionFixationConfigurer fixationConfig =
                mock(SessionManagementConfigurer.SessionFixationConfigurer.class);
        HeadersConfigurer<HttpSecurity> headersConfig = mock(HeadersConfigurer.class);
        HeadersConfigurer<HttpSecurity>.ContentTypeOptionsConfig contentTypeConfig =
                mock(HeadersConfigurer.ContentTypeOptionsConfig.class);
        HeadersConfigurer<HttpSecurity>.FrameOptionsConfig frameOptionsConfig =
                mock(HeadersConfigurer.FrameOptionsConfig.class);
        HeadersConfigurer<HttpSecurity>.ReferrerPolicyConfig referrerPolicyConfig =
                mock(HeadersConfigurer.ReferrerPolicyConfig.class);
        HeadersConfigurer<HttpSecurity>.ContentSecurityPolicyConfig cspConfig =
                mock(HeadersConfigurer.ContentSecurityPolicyConfig.class);
        DefaultSecurityFilterChain expectedChain = mock(DefaultSecurityFilterChain.class);

        when(http.authorizeHttpRequests(any())).thenAnswer(invocation -> {
            Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry> customizer =
                    invocation.getArgument(0);
            customizer.customize(authRegistry);
            return http;
        });

        when(authRegistry.requestMatchers(any(String[].class))).thenReturn(authorizedUrl);
        when(authRegistry.anyRequest()).thenReturn(authorizedUrl);
        when(authorizedUrl.permitAll()).thenReturn(authRegistry);

        when(http.sessionManagement(any())).thenAnswer(invocation -> {
            Customizer<SessionManagementConfigurer<HttpSecurity>> customizer = invocation.getArgument(0);
            customizer.customize(sessionConfig);
            return http;
        });

        when(sessionConfig.sessionCreationPolicy(any())).thenReturn(sessionConfig);
        when(sessionConfig.sessionFixation(any())).thenAnswer(invocation -> {
            Customizer<SessionManagementConfigurer<HttpSecurity>.SessionFixationConfigurer> customizer =
                    invocation.getArgument(0);
            customizer.customize(fixationConfig);
            return sessionConfig;
        });

        when(http.headers(any())).thenAnswer(invocation -> {
            Customizer<HeadersConfigurer<HttpSecurity>> customizer = invocation.getArgument(0);
            customizer.customize(headersConfig);
            return http;
        });

        when(headersConfig.contentTypeOptions(any())).thenAnswer(invocation -> {
            Customizer<HeadersConfigurer<HttpSecurity>.ContentTypeOptionsConfig> customizer =
                    invocation.getArgument(0);
            customizer.customize(contentTypeConfig);
            return headersConfig;
        });

        when(headersConfig.frameOptions(any())).thenAnswer(invocation -> {
            Customizer<HeadersConfigurer<HttpSecurity>.FrameOptionsConfig> customizer = invocation.getArgument(0);
            customizer.customize(frameOptionsConfig);
            return headersConfig;
        });

        when(headersConfig.referrerPolicy(
                ArgumentMatchers.<Customizer<HeadersConfigurer<HttpSecurity>.ReferrerPolicyConfig>>any()
        )).thenAnswer(invocation -> {
            Customizer<HeadersConfigurer<HttpSecurity>.ReferrerPolicyConfig> customizer = invocation.getArgument(0);
            customizer.customize(referrerPolicyConfig);
            return headersConfig;
        });
        
        when(headersConfig.addHeaderWriter(any())).thenReturn(headersConfig);

        when(headersConfig.contentSecurityPolicy(
                ArgumentMatchers.<Customizer<HeadersConfigurer<HttpSecurity>.ContentSecurityPolicyConfig>>any()
        )).thenAnswer(invocation -> {
            Customizer<HeadersConfigurer<HttpSecurity>.ContentSecurityPolicyConfig> customizer =
                    invocation.getArgument(0);
            customizer.customize(cspConfig);
            return headersConfig;
        });

        when(http.build()).thenReturn(expectedChain);

        SecurityFilterChain chain = config.securityFilterChain(http);

        assertNotNull(chain);
        assertEquals(expectedChain, chain);
    }
}