package com.hieuthunhat.hrm.exceptions;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/**
 * Business error with an HTTP status, e.g. 404 not found or 409 conflict.
 * Handled by GlobalExceptionHandler.
 */
@Getter
public class ApiException extends RuntimeException {
  private final HttpStatus status;

  public ApiException(HttpStatus status, String message) {
    super(message);
    this.status = status;
  }

  public static ApiException notFound(String message) {
    return new ApiException(HttpStatus.NOT_FOUND, message);
  }

  public static ApiException conflict(String message) {
    return new ApiException(HttpStatus.CONFLICT, message);
  }
}
