package ch.usi.inf.bsc.sa4.blockhop.configuration;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.http.HttpStatus;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.config.Customizer;

///
/// Security configuration for the Blockhop application.
///
/// Configures Spring Security with OAuth2 login and CORS support.
/// Defines authorization rules for API endpoints and establishes CORS
/// policies to allow cross-origin requests from the frontend application.
///
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    ///
    /// Configures the security filter chain for HTTP requests.
    ///
    /// @param http the HttpSecurity object for configuring HTTP security
    /// @return the configured SecurityFilterChain
    /// @throws IllegalStateException if an error occurs while configuring security
    ///
    @Bean
    public SecurityFilterChain filterChain(final HttpSecurity http) {
        try {
            return http
                    .cors(Customizer.withDefaults())
                    .csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/me/**").authenticated()
                            .anyRequest().authenticated())
                    .exceptionHandling(ex -> ex
                            .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                    .oauth2Login(oauth2 -> oauth2
                            .defaultSuccessUrl("http://localhost:3000/", true))
                    .logout(logout -> logout
                            .deleteCookies("JSESSIONID")
                            .logoutSuccessHandler((req, res, auth) -> res.setStatus(HttpStatus.OK.value())))
                    .build();
        } catch (final Exception e) {
            throw new IllegalStateException("Failed to configure SecurityFilterChain", e);
        }
    }

    ///
    /// Configures CORS settings.
    ///
    /// @return the configured CorsConfigurationSource
    ///
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        final CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(Boolean.TRUE);

        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}