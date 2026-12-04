package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.config;

import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.services.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {


        // Configuración de seguridad
        http
                .authorizeHttpRequests(auth -> {

                    auth
                            .requestMatchers("/", "/hello").permitAll() // Acceso anónimo
                            .requestMatchers("/admin").hasRole("ADMIN") // Solo ADMIN
                            .requestMatchers("/regions", "/provinces", "/supermarkets", "/locations", "/categories").hasAnyRole("MANAGER", "ADMIN")
                            .requestMatchers("/tickets").hasRole("NORMAL") // Solo USER
                            .anyRequest().authenticated(); // Cualquier otra solicitud requiere autenticación
                })
                .formLogin(form -> {

                    form
                            .loginPage("/login")         // Página personalizada de login
                            .defaultSuccessUrl("/")      // Redirige al inicio después del login
                            .permitAll();                // Permite acceso a la página de login a todos los usuarios
                })
                .sessionManagement(session -> {

                    session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED); // Usa sesiones cuando sea necesario
                });


        return http.build();
    }
}
