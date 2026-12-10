package com.duoc.patitas.config;

import com.duoc.patitas.repository.UsuarioRepository;
import com.duoc.patitas.security.JwtAuthFilter;
import com.duoc.patitas.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity   // habilita @PreAuthorize en los controladores
public class SecurityConfig {

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService,
                                           UsuarioRepository usuarioRepository) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)                       // API sin cookies: no aplica CSRF
            .cors(Customizer.withDefaults())                             // usa corsConfigurationSource()
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))           // necesario para la consola H2
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Autenticación pública
                .requestMatchers("/api/auth/login", "/api/auth/registro", "/api/auth/refresh", "/api/auth/logout").permitAll()
                // Documentación y consola H2
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                // Productos críticos: solo personal (esta regla va antes de la regla pública de lectura)
                .requestMatchers(HttpMethod.GET, "/api/productos/criticos").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
                // Validar un cupón en el checkout es público
                .requestMatchers(HttpMethod.GET, "/api/cupones/validar/**").permitAll()
                // Catálogo y reseñas públicas (solo lectura)
                .requestMatchers(HttpMethod.GET, "/api/productos/**", "/api/categorias/**",
                        "/api/marcas/**", "/api/resenas/**").permitAll()
                // Comprar: permitido a visitantes y clientes
                .requestMatchers(HttpMethod.POST, "/api/ordenes").permitAll()
                // Todo lo demás requiere token; el rol se valida con @PreAuthorize en cada endpoint
                .anyRequest().authenticated())
            .addFilterBefore(new JwtAuthFilter(jwtService, usuarioRepository), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origenes = Arrays.stream(allowedOrigins.split(",")).map(String::trim).toList();
        config.setAllowedOrigins(origenes);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
