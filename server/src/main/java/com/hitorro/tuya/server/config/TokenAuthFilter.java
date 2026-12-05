package com.hitorro.tuya.server.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Optional shared-token guard for REST ({@code /api/**}) and WebSocket ({@code /ws/**}).
 * Disabled when {@code tuya.server.token} is empty. The token may be sent as
 * {@code Authorization: Bearer <token>}, {@code X-Tuya-Token}, or (for browser WebSockets,
 * which cannot set headers) a {@code token} query parameter.
 */
@Component
public class TokenAuthFilter extends OncePerRequestFilter {

    private final String token;

    public TokenAuthFilter(@Value("${tuya.server.token:}") String token) {
        this.token = token == null ? "" : token;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (token.isEmpty()) {
            return true;
        }
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true; // CORS preflight carries no credentials
        }
        String path = request.getRequestURI();
        return !(path.startsWith("/api/") || path.equals("/api")
                || path.startsWith("/ws/") || path.equals("/ws"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        if (matches(provided(req))) {
            chain.doFilter(req, res);
            return;
        }
        res.setHeader("WWW-Authenticate", "Bearer");
        res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid token");
    }

    private static String provided(HttpServletRequest req) {
        String auth = req.getHeader("Authorization");
        if (auth != null && auth.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return auth.substring(7).trim();
        }
        String h = req.getHeader("X-Tuya-Token");
        if (h != null) {
            return h;
        }
        return req.getParameter("token");
    }

    private boolean matches(String given) {
        if (given == null) {
            return false;
        }
        return MessageDigest.isEqual(given.getBytes(StandardCharsets.UTF_8),
                token.getBytes(StandardCharsets.UTF_8));
    }
}
