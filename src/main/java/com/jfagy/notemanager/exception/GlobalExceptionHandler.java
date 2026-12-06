package com.jfagy.notemanager.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Handles application exceptions and provides standardized error responses. */
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * Handles missing resources by returning an HTTP 404 response.
   *
   * @param exception the resource not found exception
   * @return the problem detail describing the error
   */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ProblemDetail handleResourceNotFound(ResourceNotFoundException exception) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
  }

  /**
   * Handles resource conflicts by returning an HTTP 409 response.
   *
   * @param exception the conflict exception
   * @return the problem detail describing the conflict
   */
  @ExceptionHandler(ConflictException.class)
  public ProblemDetail handleConflict(ConflictException exception) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
  }

  /**
   * Handles validation failures by returning an HTTP 400 response.
   *
   * @param exception the validation exception
   * @return the problem detail containing field validation errors
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
    Map<String, String> errors = new LinkedHashMap<>();

    exception
        .getBindingResult()
        .getFieldErrors()
        .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");

    problem.setProperty("errors", errors);

    return problem;
  }
}
