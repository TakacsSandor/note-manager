package com.jfagy.notemanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point of the Note Manager Spring Boot application. */
@SpringBootApplication
public class NoteManagerApplication {

  /**
   * Starts the Note Manager application.
   *
   * @param args the command-line arguments
   */
  public static void main(String[] args) {
    SpringApplication.run(NoteManagerApplication.class, args);
  }
}
