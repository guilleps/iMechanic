package com.imechanic.back_project.common.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

/**
 * Arma y lee las cookies de sesión.
 * <ul>
 *   <li>Acceso: JWT de vida corta, se envía a toda la API (/api).</li>
 *   <li>Refresh: token opaco de vida larga, solo viaja a /api/auth (renovar y cerrar sesión).</li>
 * </ul>
 */
@Component
public class AuthCookieService {

    public static final String ACCESS_COOKIE = "imechanic_access";
    public static final String REFRESH_COOKIE = "imechanic_refresh";
    static final String ACCESS_PATH = "/api";
    static final String REFRESH_PATH = "/api/auth";

    private final AuthCookieProperties properties;

    public AuthCookieService(AuthCookieProperties properties) {
        this.properties = properties;
    }

    public ResponseCookie accessCookie(String token, Duration maxAge) {
        return build(ACCESS_COOKIE, token, ACCESS_PATH, maxAge);
    }

    public ResponseCookie refreshCookie(String token, Duration maxAge) {
        return build(REFRESH_COOKIE, token, REFRESH_PATH, maxAge);
    }

    public ResponseCookie clearAccessCookie() {
        return build(ACCESS_COOKIE, "", ACCESS_PATH, Duration.ZERO);
    }

    public ResponseCookie clearRefreshCookie() {
        return build(REFRESH_COOKIE, "", REFRESH_PATH, Duration.ZERO);
    }

    public Optional<String> readAccessToken(HttpServletRequest request) {
        return read(request, ACCESS_COOKIE);
    }

    public Optional<String> readRefreshToken(HttpServletRequest request) {
        return read(request, REFRESH_COOKIE);
    }

    private ResponseCookie build(String name, String value, String path, Duration maxAge) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(properties.secure())
                .sameSite(properties.sameSite())
                .path(path)
                .maxAge(maxAge);
        if (StringUtils.hasText(properties.domain())) {
            builder.domain(properties.domain());
        }
        return builder.build();
    }

    private static Optional<String> read(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(StringUtils::hasText)
                .findFirst();
    }
}
