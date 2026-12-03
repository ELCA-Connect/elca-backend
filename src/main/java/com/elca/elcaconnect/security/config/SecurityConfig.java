package com.elca.elcaconnect.security.config;


import com.elca.elcaconnect.config.CorsProperties;
import com.elca.elcaconnect.config.SecurityProperties;
import com.elca.elcaconnect.security.handler.RestAccessDeniedHandler;
import com.elca.elcaconnect.security.handler.RestAuthenticationEntryPoint;
import com.elca.elcaconnect.security.jwt.KeycloakJwtAuthenticationConverter;
import com.elca.elcaconnect.wearable.security.WearableAuthenticationFailureWriter;
import com.elca.elcaconnect.wearable.security.WearableDeviceAuthenticationFilter;
import com.elca.elcaconnect.wearable.security.WearableDeviceAuthenticator;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
@EnableWebSecurity
@RequiredArgsConstructor
@EnableConfigurationProperties({SecurityProperties.class, CorsProperties.class})
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SecurityConfig {
    RestAuthenticationEntryPoint authenticationEntryPoint;
    RestAccessDeniedHandler accessDeniedHandler;
    KeycloakJwtAuthenticationConverter jwtAuthenticationConverter;
    CorsProperties corsProperties;
    WearableDeviceAuthenticator wearableDeviceAuthenticator;
    WearableAuthenticationFailureWriter wearableFailureWriter;

    private static final String[] PUBLIC_ENDPOINTS_SWAGGER = {
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/swagger-ui/index.html"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, WearableDeviceAuthenticator wearableDeviceAuthenticator,
                                                   WearableAuthenticationFailureWriter wearableFailureWriter) throws Exception {

        WearableDeviceAuthenticationFilter wearableFilter = new WearableDeviceAuthenticationFilter(wearableDeviceAuthenticator, wearableFailureWriter);
        http
                .csrf(AbstractHttpConfigurer::disable)
                .addFilterBefore(wearableFilter, BearerTokenAuthenticationFilter.class)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/v1/device/**").hasRole("DEVICE")
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/ai/chat").permitAll()
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/elder-profiles/**").hasRole("FAMILY_MEMBER")
                        .requestMatchers("/api/v1/users/**").authenticated()
                        .requestMatchers(HttpMethod.GET,PUBLIC_ENDPOINTS_SWAGGER).permitAll()
                        .anyRequest().authenticated()
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))

                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter))
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(corsProperties.getAllowedOrigins());

        configuration.setAllowedMethods(List.of(
                HttpMethod.GET.name(),
                HttpMethod.POST.name(),
                HttpMethod.PUT.name(),
                HttpMethod.PATCH.name(),
                HttpMethod.DELETE.name(),
                HttpMethod.OPTIONS.name()
        ));

        configuration.setAllowedHeaders(List.of(
                HttpHeaders.AUTHORIZATION,
                HttpHeaders.CONTENT_TYPE,
                HttpHeaders.ACCEPT,
                HttpHeaders.ORIGIN,
                "X-Request-Id",
                "Idempotency-Key"
        ));

        configuration.setExposedHeaders(List.of("X-Request-Id"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
