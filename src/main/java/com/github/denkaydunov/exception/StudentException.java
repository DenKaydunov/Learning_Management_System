package com.github.denkaydunov.exception;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.NonNull;
import org.springframework.http.HttpStatus;

public class StudentException extends LmsException {

  protected StudentException(String errorCode, HttpStatus status, Object... args) {
    super(errorCode, status, args);
  }

  /**
   * Exception if student not found.
   */
  public static class NotFound extends StudentException {
    public NotFound(@NonNull UUID id) {
      super("student.not.found", HttpStatus.NOT_FOUND, id);
    }
  }

  /**
   * Exception if a student with such an email already exists.
   */
  public static class AlreadyExists extends StudentException {
    public AlreadyExists(@NonNull String email) {
      super("student.already.exists", HttpStatus.CONFLICT, email);
    }
  }

  /**
   * Exclusion when insufficient balance of coins.
   */
  public static class InsufficientBalance extends StudentException {
    public InsufficientBalance(@NonNull BigDecimal price, @NonNull BigDecimal required) {
      super("student.insufficient.balance", HttpStatus.BAD_REQUEST, price, required);
    }
  }

  public static class AlreadyEnrolled extends StudentException {
    public AlreadyEnrolled(String courseTitle) {
      super("student.already.enrolled", HttpStatus.CONFLICT, courseTitle);
    }
  }
}
