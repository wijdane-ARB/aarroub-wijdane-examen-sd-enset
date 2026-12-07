package ma.enset.gatewayservice.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    @Bean
    MapReactiveUserDetailsService users(@Value("${BANK_ADMIN_PASSWORD}") String admin,
                                       @Value("${BANK_READER_PASSWORD}") String reader) {
        if (admin.length() < 12 || reader.length() < 12 || admin.equals(reader)) {
            throw new IllegalArgumentException("Configure distinct BANK_ADMIN_PASSWORD and BANK_READER_PASSWORD values (minimum 12 characters)");
        }
        var encoder = new BCryptPasswordEncoder();
        return new MapReactiveUserDetailsService(
            User.withUsername("admin").password(encoder.encode(admin)).roles("ADMIN").build(),
            User.withUsername("reader").password(encoder.encode(reader)).roles("READER").build());
    }

    @Bean
    SecurityWebFilterChain security(ServerHttpSecurity http) {
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of("http://localhost:5173"));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return http
            .cors(c -> c.configurationSource(source))
            // This local POC uses explicit Authorization headers and no cookie session.
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
            .requestCache(ServerHttpSecurity.RequestCacheSpec::disable)
            .authorizeExchange(a -> a
                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .pathMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                .pathMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                .pathMatchers(HttpMethod.GET, "/api/beneficiaries", "/api/beneficiaries/**", "/api/transfers", "/api/transfers/**", "/api/chat/tools").hasAnyRole("ADMIN", "READER")
                .pathMatchers(HttpMethod.POST, "/api/chat").hasAnyRole("ADMIN", "READER")
                .pathMatchers("/api/beneficiaries", "/api/beneficiaries/**", "/api/transfers", "/api/transfers/**").hasRole("ADMIN")
                .anyExchange().denyAll())
            .httpBasic(b -> {})
            .build();
    }
}
