package com.github.denkaydunov.exception;

import java.util.Arrays;
import lombok.Getter;
import lombok.NonNull;
import org.springframework.http.HttpStatus;

@Getter
public abstract class LmsException extends RuntimeException {
  private final String errorCode;
  private final HttpStatus status;
  private final Object[] args;

  protected LmsException(@NonNull String errorCode, @NonNull HttpStatus status, Object... args) {
    super("LMS error: %s, params: %s".formatted(errorCode, Arrays.toString(args)));
    this.errorCode = errorCode;
    this.status = status;
    this.args = args;
  }
}
