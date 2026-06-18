package com.semijoiaserp.log;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Registra cada requisição da API (RF27 - logs técnicos: requisições da API).
 */
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Autowired
    private ApplicationLogService applicationLogService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        filterChain.doFilter(request, response);

        String uri = request.getRequestURI();
        // Registra apenas chamadas de API (evita ruído de assets e do próprio Swagger)
        if (uri.startsWith("/api/") && !uri.startsWith("/v3/api-docs")) {
            try {
                applicationLogService.requisicao(request.getMethod() + " " + uri, response.getStatus());
            } catch (Exception ignored) {
            }
        }
    }
}
