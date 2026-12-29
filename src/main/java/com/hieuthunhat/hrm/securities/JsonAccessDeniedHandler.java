package com.hieuthunhat.hrm.securities;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

@Component
public class JsonAccessDeniedHandler implements AccessDeniedHandler {
  private final JsonMapper jsonMapper;

  public JsonAccessDeniedHandler(JsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  @Override
  public void handle(HttpServletRequest request, HttpServletResponse response,
      AccessDeniedException accessDeniedException) throws IOException, ServletException {
    response.setStatus(403);
    response.setContentType("application/problem+json");

    Map<String, Object> body = new LinkedHashMap<>();

    body.put("status", 403);
    body.put("detail", "Unauthorized access");
    body.put("error", "FORBIDDEN");
    body.put("title", "Forbidden");
    body.put("instance", request.getRequestURI());

    jsonMapper.writeValue(response.getOutputStream(), body);
  }

}
