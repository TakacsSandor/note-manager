package com.jfagy.notemanager.exception;

/** Indicates a conflict with the current state of a resource. */
public class ConflictException extends RuntimeException {

  /**
   * Creates a conflict exception with the specified message.
   *
   * @param message the exception message
   */
  public ConflictException(String message) {
    super(message);
  }
}
