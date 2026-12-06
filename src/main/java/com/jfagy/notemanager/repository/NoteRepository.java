package com.jfagy.notemanager.repository;

import com.jfagy.notemanager.entity.Note;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Provides database access operations for notes. */
public interface NoteRepository extends JpaRepository<Note, Long> {

  /**
   * Returns all notes belonging to the specified category.
   *
   * @param categoryId the category identifier
   * @return the list of notes belonging to the category
   */
  List<Note> findAllByCategoryId(Long categoryId);

  /**
   * Checks whether the specified category contains any notes.
   *
   * @param categoryId the category identifier
   * @return true if the category contains notes, false otherwise
   */
  boolean existsByCategoryId(Long categoryId);
}
