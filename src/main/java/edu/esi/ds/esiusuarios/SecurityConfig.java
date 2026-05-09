package edu.esi.ds.esiusuarios;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
               // OWASP A01 - Control de acceso / CSRF:
        // La API es stateless: el frontend (Angular) autentica cada petición
        // enviando explícitamente un token UUID almacenado en localStorage.
        // Al no usar cookies de sesión para autenticar, los ataques CSRF no
        // son aplicables: una web maliciosa no puede leer localStorage de otro
        // dominio ni inyectar el token en las cabeceras de la petición.
        http.csrf(csrf -> csrf.disable()).authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .httpBasic(httpBasic -> httpBasic.disable()).formLogin(formLogin -> formLogin.disable());

        // OWASP A05 - Security Misconfiguration:
        // X-Frame-Options: DENY evita clickjacking (cargar la app en un iframe
        // malicioso).
        // X-Content-Type-Options: nosniff evita que el navegador ejecute ficheros
        // con tipo MIME incorrecto (ej: un .jpg que en realidad es JavaScript).
        http.headers(headers -> headers.frameOptions(frame -> frame.deny()));

        return http.build();
    }
}