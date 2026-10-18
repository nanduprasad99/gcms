package com.nandu.gcms.config;

import com.nandu.gcms.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter =
                jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .cors(Customizer.withDefaults())

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        // =========================
                        // PUBLIC ENDPOINTS
                        // =========================
                        .requestMatchers(
                                "/api/auth/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()


                        // =========================
                        // CUSTOMER
                        // STAFF can read customers for return requests.
                        // Only ADMIN can create/update/delete customers.
                        // =========================
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/customers/**")
                        .hasAnyRole("ADMIN", "STAFF")

                        .requestMatchers(
                                "/api/customers/**")
                        .hasRole("ADMIN")


                        // =========================
                        // CYLINDER
                        // =========================
                        .requestMatchers(
                                "/api/cylinders/**")
                        .hasRole("ADMIN")


                        // =========================
                        // BOOKING - ADMIN
                        // =========================
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/bookings")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/bookings/*")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/bookings/*/assign-staff/*")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/bookings/*")
                        .hasRole("ADMIN")


                        // =========================
                        // BOOKING - STAFF
                        // =========================
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/bookings/*/cylinders")
                        .hasRole("STAFF")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/bookings/*/loaded")
                        .hasRole("STAFF")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/bookings/*/deliver")
                        .hasRole("STAFF")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/bookings/*/return")
                        .hasRole("STAFF")


                        // =========================
                        // BOOKING - VIEW
                        // =========================
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/bookings/**")
                        .hasAnyRole("ADMIN", "STAFF")


                        // =========================
                        // CYLINDER RETURN - STAFF
                        // =========================

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/cylinder-returns")
                        .hasRole("STAFF")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/cylinder-returns/booking/*")
                        .hasRole("STAFF")

                        // STAFF can view own requests; ADMIN can view all.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/cylinder-returns",
                                "/api/cylinder-returns/booking/*")
                        .hasAnyRole("ADMIN", "STAFF")


                        // =========================
                        // CYLINDER RETURN - ADMIN
                        // =========================

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/cylinder-returns/*/approve")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/cylinder-returns/*/reject")
                        .hasRole("ADMIN")


                        // =========================
                        // REFILL - ADMIN
                        // =========================

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/refills")
                        .hasAnyRole("ADMIN", "STAFF")


                        // =========================
                        // REFILL - VIEW
                        // =========================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/refills")
                        .hasAnyRole("ADMIN", "STAFF")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/refills/*")
                        .hasAnyRole("ADMIN", "STAFF")


                        // =========================
                        // REFILL - STAFF
                        // =========================

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/refills/*/load")
                        .hasRole("STAFF")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/refills/*/complete")
                        .hasRole("STAFF")


                        // =========================
                        // EVERYTHING ELSE
                        // =========================
                        .anyRequest()
                        .authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.addAllowedOrigin(
                "http://localhost:5173");

        configuration.addAllowedMethod("*");

        configuration.addAllowedHeader("*");

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration);

        return source;
    }
}