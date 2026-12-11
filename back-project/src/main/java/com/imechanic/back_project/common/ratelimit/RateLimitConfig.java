package com.imechanic.back_project.common.ratelimit;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.List;

import static com.imechanic.back_project.common.ratelimit.RateLimitRule.Counts.ALL;
import static com.imechanic.back_project.common.ratelimit.RateLimitRule.Counts.FAILURES;

/** Límites por IP de los endpoints públicos de autenticación. */
@Configuration
@EnableConfigurationProperties(RateLimitProperties.class)
@ConditionalOnProperty(prefix = "app.rate-limit", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RateLimitConfig {

    @Bean
    public RateLimiter rateLimiter() {
        return new RateLimiter();
    }

    @Bean
    public List<RateLimitRule> rateLimitRules(RateLimitProperties properties) {
        String register = "Demasiados registros desde esta conexión.";
        String emails = "Demasiadas solicitudes de correo.";
        String links = "Demasiados enlaces incorrectos.";
        return List.of(
                // Probar contraseñas en muchas cuentas (el bloqueo por correo ya cubre una sola cuenta).
                RateLimitRule.of("login", HttpMethod.POST, "/api/auth/login", FAILURES,
                        properties.login(), "Demasiados intentos de inicio de sesión."),
                // Cuentas falsas y correos de confirmación en masa.
                RateLimitRule.of("register", HttpMethod.POST, "/api/auth/register/workshop", ALL,
                        properties.register(), register),
                RateLimitRule.of("register", HttpMethod.POST, "/api/auth/register/customer", ALL,
                        properties.register(), register),
                // Llenar la bandeja de alguien con correos.
                RateLimitRule.of("email-request", HttpMethod.POST, "/api/auth/resend-confirmation", ALL,
                        properties.emailRequest(), emails),
                RateLimitRule.of("email-request", HttpMethod.POST, "/api/auth/password/forgot", ALL,
                        properties.emailRequest(), emails),
                // Adivinar tokens de los enlaces.
                RateLimitRule.of("account-token", HttpMethod.POST, "/api/auth/confirm", FAILURES,
                        properties.accountToken(), links),
                RateLimitRule.of("account-token", HttpMethod.POST, "/api/auth/activate", FAILURES,
                        properties.accountToken(), links),
                RateLimitRule.of("account-token", HttpMethod.POST, "/api/auth/password/reset", FAILURES,
                        properties.accountToken(), links));
    }

    /** Justo después de la cadena de Spring Security (que agrega las cabeceras CORS). */
    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilter(
            List<RateLimitRule> rateLimitRules, RateLimiter rateLimiter, RateLimitProperties properties,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        FilterRegistrationBean<RateLimitFilter> registration = new FilterRegistrationBean<>(
                new RateLimitFilter(rateLimitRules, rateLimiter, properties.clientIpHeader(), resolver));
        registration.setOrder(SecurityFilterProperties.DEFAULT_FILTER_ORDER + 1);
        registration.addUrlPatterns("/api/*");
        return registration;
    }

    @Bean
    public RateLimitCleanup rateLimitCleanup(RateLimiter rateLimiter) {
        return new RateLimitCleanup(rateLimiter);
    }

    /** Libera la memoria de las IPs que ya no tienen intentos pendientes. */
    public record RateLimitCleanup(RateLimiter rateLimiter) {

        @Scheduled(fixedDelayString = "${app.rate-limit.cleanup-interval:PT10M}",
                initialDelayString = "${app.rate-limit.cleanup-interval:PT10M}")
        public void evictIdle() {
            rateLimiter.evictIdle();
        }
    }
}
