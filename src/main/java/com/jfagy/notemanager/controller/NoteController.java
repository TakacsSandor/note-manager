package com.jfagy.notemanager.controller;

import com.jfagy.notemanager.dto.NoteRequest;
import com.jfagy.notemanager.dto.NoteResponse;
import com.jfagy.notemanager.service.NoteService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for managing notes. */
@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

  private final NoteService noteService;

  /**
   * Returns all notes or filters them by category.
   *
   * @param categoryId the optional category identifier
   * @return the list of matching notes
   */
  @GetMapping
  public List<NoteResponse> findAll(@RequestParam(required = false) Long categoryId) {
    if (categoryId != null) {
      return noteService.findByCategoryId(categoryId);
    }

    return noteService.findAll();
  }

  /**
   * Returns a note by its identifier.
   *
   * @param id the note identifier
   * @return the requested note
   */
  @GetMapping("/{id}")
  public NoteResponse findById(@PathVariable Long id) {
    return noteService.findById(id);
  }

  /**
   * Creates a new note.
   *
   * @param request the note data
   * @return the created note
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public NoteResponse create(@Valid @RequestBody NoteRequest request) {
    return noteService.create(request);
  }

  /**
   * Updates an existing note, including its category.
   *
   * @param id the note identifier
   * @param request the updated note data
   * @return the updated note
   */
  @PutMapping("/{id}")
  public NoteResponse update(@PathVariable Long id, @Valid @RequestBody NoteRequest request) {

    return noteService.update(id, request);
  }

  /**
   * Deletes a note by its identifier.
   *
   * @param id the note identifier
   */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    noteService.delete(id);
  }
}
