package fr.mnhn.collections.collection_chat.technical.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    /**
     * Security filter chain configuration for secured endpoints.
     *
     * @param http {@link HttpSecurity}
     * @return {@link SecurityFilterChain}
     * @throws Exception configuration error
     */
    @Bean
    public SecurityFilterChain authenticatedSecurityFilterChain(HttpSecurity http) throws Exception {

        // State-less session (state in access-token only)
        http.httpBasic(AbstractHttpConfigurer::disable);
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        // Enable CSRF
        http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));
        // CORS configuration
        http.cors(AbstractHttpConfigurer::disable);
        // OAuth2 resource server mode and authentication mapping
        http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        // Request access rules : authentication needed
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/collections-room/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/collections-room-internal/**").permitAll()
                // Actuator paths
                .requestMatchers("/actuator/**").permitAll()
                // Swagger paths
                .requestMatchers("/v3/api-docs/**").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/swagger-ui.html").permitAll()
                .anyRequest().authenticated());
        return http.build();
    }
}
