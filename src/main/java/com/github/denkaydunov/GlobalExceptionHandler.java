package com.github.denkaydunov;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  public static final String TIMESTAMP = "timestamp";
  public static final String ERRORS = "errors";

  /**
   * Handles DTO validation errors triggered by @Valid annotation.
   * Collects all field errors and returns them in a structured Map.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleValidationException(MethodArgumentNotValidException ex) {
    log.warn("Validation failed: {}", ex.getMessage());

    ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.BAD_REQUEST,
        "Validation failed for one or more fields"
    );
    problemDetail.setTitle("Bad Request");

    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult().getFieldErrors().forEach(error ->
        errors.put(error.getField(), error.getDefaultMessage())
    );

    problemDetail.setProperty(ERRORS, errors);
    problemDetail.setProperty(TIMESTAMP, LocalDateTime.now());
    return problemDetail;
  }

  /**
   * Handles cases where a requested database entity is not found.
   */
  @ExceptionHandler(EntityNotFoundException.class)
  public ProblemDetail handleNotFound(EntityNotFoundException ex) {
    log.error("Entity not found: {}", ex.getMessage());

    ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.NOT_FOUND,
        ex.getMessage()
    );
    problemDetail.setTitle("Entity Not Found");
    problemDetail.setProperty(TIMESTAMP, LocalDateTime.now());
    return problemDetail;
  }

  /**
   * Catch-all handler for unexpected server-side exceptions.
   * Logs the full stack trace for internal debugging.
   */
  @ExceptionHandler(Exception.class)
  public ProblemDetail handleGlobalException(Exception ex) {
    log.error("Unexpected error occurred: ", ex);

    ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "An unexpected error occurred"
    );
    problemDetail.setTitle("Server Error");
    problemDetail.setProperty("rawMessage", ex.getMessage());
    problemDetail.setProperty(TIMESTAMP, LocalDateTime.now());
    return problemDetail;
  }
}