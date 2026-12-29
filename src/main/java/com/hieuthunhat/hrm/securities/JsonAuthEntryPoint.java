package com.hieuthunhat.hrm.securities;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

@Component
public class JsonAuthEntryPoint implements AuthenticationEntryPoint {
  private final JsonMapper jsonMapper;

  public JsonAuthEntryPoint(JsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  @Override
  public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
      throws IOException, ServletException {
    response.setStatus(401);
    response.setContentType("application/problem+json");

    Map<String, Object> body = new LinkedHashMap<>();

    body.put("title", "Unauthorized");
    body.put("status", 401);
    body.put("detail", "Authentication required");
    body.put("instance", request.getRequestURI());
    body.put("error", "UNAUTHORIZED");

    jsonMapper.writeValue(response.getOutputStream(), body);

  }
}
