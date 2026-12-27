package com.hieuthunhat.hrm.exceptions;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Turns exceptions thrown by controllers/services into JSON error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  /**
   * @Valid failed: return 400 with one message per invalid field.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> errors = new LinkedHashMap<>();
    for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
      errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
    }
    ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Validation failed");
    problem.setProperty("errors", errors);
    return problem;
  }

  /**
   * Body is not valid JSON, or a field has the wrong type (e.g. dob = "abc").
   */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex) {
    return problem(HttpStatus.BAD_REQUEST, "MALFORMED_JSON", "Malformed request body");
  }

  /**
   * Path variable / query param of the wrong type, e.g. /api/employees/abc.
   */
  @ExceptionHandler(TypeMismatchException.class)
  public ProblemDetail handleTypeMismatch(TypeMismatchException ex) {
    return problem(HttpStatus.BAD_REQUEST, "INVALID_PARAMETER", "Invalid value for " + ex.getPropertyName());
  }

  /**
   * Business errors thrown by services.
   */
  @ExceptionHandler(ApiException.class)
  public ProblemDetail handleApiException(ApiException ex) {
<<<<<<< HEAD
=======
<<<<<<< Updated upstream
    return ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
=======
>>>>>>> e2f324d (wip)
    return problem(ex.getStatus(), ex.getStatus().name(), ex.getMessage());
  }

  /**
<<<<<<< HEAD
   * Anything else. Spring MVC's own errors (404 no route, 405, ...) keep their status;
=======
   * Anything else. Spring MVC's own errors (404 no route, 405, ...) keep their
   * status;
>>>>>>> e2f324d (wip)
   * real failures become 500 and the details stay in the server log only.
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {
    if (ex instanceof ErrorResponse errorResponse) {
      return ResponseEntity.status(errorResponse.getStatusCode())
          .headers(errorResponse.getHeaders())
          .body(errorResponse.getBody());
    }
    log.error("Unhandled exception", ex);
    return ResponseEntity.internalServerError()
        .body(problem(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected server error"));
  }

  private static ProblemDetail problem(HttpStatus status, String code, String detail) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setProperty("error", code);
    return problem;
<<<<<<< HEAD
=======
>>>>>>> Stashed changes
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ProblemDetail handleUnauthorizDeniedException(AccessDeniedException ex) {
    return problem(HttpStatus.FORBIDDEN, "FORBIDDEN", "Unauthorized access");
>>>>>>> e2f324d (wip)
  }
}
