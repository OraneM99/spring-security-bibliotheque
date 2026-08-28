package fr.simplon.bibliotheque.security;

import fr.simplon.bibliotheque.service.AuthService;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String BOOK_URL = "/api/books/**";
    private static final String ADMIN_ROLE = "ROLE_ADMIN";
    private static final String USER_ROLE = "ROLE_USER";

    /**
     * Méthode pour encoder le mot de passe de l'utilisateur lors de la création
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Méthode utilisée pour vérifier qu'un couple username/password est correct
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(AuthService authService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(authService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * Point d'entrée central pour que le AuthController puisse déclencher une authentification
     */
    @Bean
    public AuthenticationManager authenticationManager(DaoAuthenticationProvider authenticationProvider) {
        return new ProviderManager(authenticationProvider);
    }

    /**
     * Autoriser les méthodes HTTP nécessaires au frontend ainsi que la header "Authorization"
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Définit les règles globales de sécurité HTTP de l'application
     * — les routes publiques et celles qui nécessitent une authentification
     * — gérer les CORS, CSRF, sessions, etc.
     * <p>
     * Configuration le plus haut niveau qui orchestre tout le reste.
     */
    @Bean
    @SuppressWarnings("java:S4502") // CSRF non pertinent : authentification par JWT, pas de cookie de session
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter) {
        try {
            return http
                    .csrf(AbstractHttpConfigurer::disable)
                    .cors(Customizer.withDefaults())
                    .sessionManagement(session -> session
                            .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                            .requestMatchers(HttpMethod.GET, BOOK_URL).hasAuthority(USER_ROLE)
                            .requestMatchers(HttpMethod.POST, BOOK_URL).hasAuthority(ADMIN_ROLE)
                            .requestMatchers(HttpMethod.PUT, BOOK_URL).hasAuthority(ADMIN_ROLE)
                            .requestMatchers(HttpMethod.DELETE, BOOK_URL).hasAuthority(ADMIN_ROLE)
                            .anyRequest().authenticated())
                    .build();
        } catch (Exception e) {
            throw new BeanInitializationException("Échec de configuration de la chaîne de sécurité", e);
        }
    }
}
