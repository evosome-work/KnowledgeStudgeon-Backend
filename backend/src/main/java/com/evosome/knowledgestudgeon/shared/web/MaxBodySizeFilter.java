package com.evosome.knowledgestudgeon.shared.web;

import com.evosome.knowledgestudgeon.shared.config.KsProperties;
import com.evosome.knowledgestudgeon.shared.error.ApiError;
import com.evosome.knowledgestudgeon.shared.error.ApiErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Request body is capped at 16 KB (API Conventions / Non-functional). */
@Component
@RequiredArgsConstructor
public class MaxBodySizeFilter extends OncePerRequestFilter {

    private final KsProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/api/") || HttpMethod.OPTIONS.matches(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long limit = properties.getBodyLimitBytes();
        long contentLength = request.getContentLengthLong();
        if (contentLength > limit) {
            response.setStatus(400);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(response.getOutputStream(), ApiError.of(
                    400, ApiErrorCode.VALIDATION_ERROR, "Request body too large",
                    "Body must not exceed " + limit + " bytes"));
            return;
        }
        // Guard against lying Content-Length: wrap with a hard read limit.
        chain.doFilter(new LimitedBodyRequest(request, limit), response);
    }
}
