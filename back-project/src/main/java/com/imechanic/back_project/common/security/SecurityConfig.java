package com.imechanic.back_project.common.security;

import jakarta.servlet.DispatcherType;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.util.StringUtils;

/**
 * API sin sesión en el servidor: cada petición se autentica con el JWT de la cookie HttpOnly de acceso.
 *
 * Como el navegador envía las cookies solo, CSRF está activo (modo SPA): el frontend lee la cookie
 * XSRF-TOKEN (o GET /api/auth/csrf) y la devuelve en la cabecera X-XSRF-TOKEN en cada POST/PUT/PATCH/DELETE.
 * Las dos protecciones se complementan: SameSite frena a otros sitios y el token frena a otros subdominios.
 *
 * Las reglas por ruta son la primera barrera; los permisos finos por rol están en los controladores
 * (@PreAuthorize) y la pertenencia al taller se valida en los servicios.
 */
@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties({JwtProperties.class, AuthCookieProperties.class})
public class SecurityConfig {

    private static final String[] PUBLIC_AUTH_POSTS = {
            "/api/auth/login", "/api/auth/refresh", "/api/auth/logout",
            "/api/auth/register/workshop", "/api/auth/register/customer",
            "/api/auth/confirm", "/api/auth/resend-confirmation", "/api/auth/activate",
            "/api/auth/password/forgot", "/api/auth/password/reset"};

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, TokenService tokenService,
                                                   SessionValidator sessionValidator,
                                                   AuthCookieService cookieService,
                                                   AuthCookieProperties cookieProperties,
                                                   RestAuthenticationEntryPoint entryPoint) throws Exception {
        return http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository(cookieProperties))
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))
                .cors(Customizer.withDefaults())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(entryPoint))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                        .requestMatchers("/error").permitAll()
                        // Autenticación (registro, enlaces del correo, inicio y cierre de sesión)
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, PUBLIC_AUTH_POSTS).permitAll()
                        .requestMatchers("/api/auth/me", "/api/auth/me/**").authenticated()
                        // Catálogo de marcas y modelos: lo usan el personal y los clientes
                        .requestMatchers(HttpMethod.GET, "/api/vehicle-catalog/**").authenticated()
                        // Gestión del taller: administrador y atención al cliente (permisos finos en cada endpoint)
                        .requestMatchers("/api/workshop/**").hasAnyRole("WORKSHOP_ADMIN", "RECEPTIONIST")
                        .requestMatchers("/api/mechanic/**").hasRole("MECHANIC")
                        .requestMatchers("/api/customer/**").hasRole("CUSTOMER")
                        // Fotos de evidencia guardadas en disco (nombres aleatorios no adivinables)
                        .requestMatchers(HttpMethod.GET, "/media/**").permitAll()
                        .requestMatchers(HttpMethod.HEAD, "/media/**").permitAll()
                        // Documentación: solo existe si springdoc está habilitado (perfil dev).
                        .requestMatchers(HttpMethod.GET, "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                        .permitAll()
                        // Health check para la plataforma de despliegue (sin detalles internos).
                        .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/liveness",
                                "/actuator/health/readiness").permitAll()
                        // Todo lo que no esté declarado arriba queda cerrado por defecto.
                        .anyRequest().denyAll())
                .addFilterBefore(new AccessTokenCookieFilter(tokenService, sessionValidator, cookieService),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /** Cookie XSRF-TOKEN legible por el frontend (no es secreta: solo sirve junto con la cabecera). */
    private static CookieCsrfTokenRepository csrfTokenRepository(AuthCookieProperties properties) {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieCustomizer(cookie -> {
            cookie.secure(properties.secure()).sameSite(properties.sameSite()).path("/");
            if (StringUtils.hasText(properties.domain())) {
                cookie.domain(properties.domain());
            }
        });
        return repository;
    }

    /**
     * Valida correo y contraseña. DaoAuthenticationProvider compara el hash en tiempo constante
     * y responde igual exista o no el correo (no revela qué cuentas están registradas).
     * El estado de la cuenta (sin confirmar, desactivada) se informa solo después de validar la contraseña.
     */
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        provider.setPreAuthenticationChecks(user -> { });
        provider.setPostAuthenticationChecks(user -> {
            if (!user.isAccountNonLocked()) {
                throw new LockedException("Cuenta desactivada");
            }
            if (!user.isEnabled()) {
                throw new DisabledException("Cuenta sin confirmar");
            }
        });
        return new ProviderManager(provider);
    }
}
