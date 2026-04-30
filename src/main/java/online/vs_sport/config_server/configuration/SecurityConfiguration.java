package online.vs_sport.config_server.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    @Order(1)
    @ConditionalOnProperty(value = "security.endpoint.decrypt.enabled", havingValue = "false", matchIfMissing = true)
    public SecurityFilterChain denyDecryptFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/decrypt")
                .csrf(csrf -> csrf.disable())  // Новый синтаксис
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().denyAll()
                );
        return http.build();
    }

    @Bean
    @Order(2)
    @ConditionalOnProperty(value = "security.endpoint.decrypt.enabled", havingValue = "true", matchIfMissing = false)
    public SecurityFilterChain permitAllFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())  // Новый синтаксис
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );
        return http.build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**")  // игнорировать для API
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**").permitAll()
                        .anyRequest().authenticated()
                );
        return http.build();
    }
}