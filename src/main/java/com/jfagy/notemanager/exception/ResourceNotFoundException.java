package com.jfagy.notemanager.exception;

/** Indicates that a requested resource could not be found. */
public class ResourceNotFoundException extends RuntimeException {

  /**
   * Creates a resource not found exception with the specified message.
   *
   * @param message the exception message
   */
  public ResourceNotFoundException(String message) {
    super(message);
  }
}
