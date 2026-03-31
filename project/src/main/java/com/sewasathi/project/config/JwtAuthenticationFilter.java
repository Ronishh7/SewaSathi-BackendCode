package com.sewasathi.project.config;

import com.sewasathi.project.util.JwtUtil;
import jakarta.annotation.Nonnull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            @Nonnull HttpServletRequest request,
            @Nonnull HttpServletResponse response,
            @Nonnull FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();

        // ✅ PUBLIC ROUTES - BYPASS JWT CHECK
        if (path.startsWith("/api/auth") || path.startsWith("/api/users") || path.startsWith("/api/services")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");

        // ✅ NO TOKEN? BYPASS (CRITICAL FIX)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("No JWT token in header - bypassing auth");
            filterChain.doFilter(request, response);
            return;
        }

        final String jwtToken = authHeader.substring(7);

        // ✅ INVALID TOKEN FORMAT? BYPASS (CRASH PREVENTION)
        if (jwtToken == null || jwtToken.trim().isEmpty() || !jwtToken.contains(".")) {
            log.warn("Invalid JWT format: {}", jwtToken != null ? jwtToken.substring(0, Math.min(10, jwtToken.length())) : "null");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            final String username = jwtUtil.extractUsername(jwtToken);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (jwtUtil.validateToken(jwtToken, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("JWT authenticated user: {}", username);
                }
            }
        } catch (Exception e) {
            log.warn("JWT processing failed for token: {} - {}", jwtToken.substring(0, 20), e.getMessage());
            // ✅ DON'T CRASH - CONTINUE WITHOUT AUTH
        }

        filterChain.doFilter(request, response);
    }
}