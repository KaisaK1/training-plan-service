package com.trainingplan.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class ApiKeyFilter extends OncePerRequestFilter {

  private static final String HEADER = "X-API-KEY";

  private final byte[] expectedKey;

  public ApiKeyFilter(String apiKey) {
    if (apiKey == null || apiKey.isBlank()) {
      throw new IllegalStateException("API_SECRET must be configured");
    }

    this.expectedKey = apiKey.getBytes(StandardCharsets.UTF_8);
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    String providedKey = request.getHeader(HEADER);

    if (providedKey == null
        || !MessageDigest.isEqual(expectedKey, providedKey.getBytes(StandardCharsets.UTF_8))) {

      SecurityContextHolder.clearContext();

      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.setContentType("application/json");
      response.setCharacterEncoding("UTF-8");

      response.getWriter().write("{\"error\":\"Unauthorized\"}");

      return;
    }

    var authentication =
        new UsernamePasswordAuthenticationToken(
            "owner", null, List.of(new SimpleGrantedAuthority("ROLE_OWNER")));

    var context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(authentication);
    SecurityContextHolder.setContext(context);

    filterChain.doFilter(request, response);
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getServletPath();

    return path.equals("/docs")
        || path.startsWith("/docs/")
        || path.equals("/swagger-ui.html")
        || path.startsWith("/swagger-ui/")
        || path.equals("/swagger-ui")
        || path.equals("/api/docs")
        || path.startsWith("/api/docs/");
  }
}
