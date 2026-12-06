package com.jfagy.notemanager.service;

import com.jfagy.notemanager.dto.NoteRequest;
import com.jfagy.notemanager.dto.NoteResponse;
import com.jfagy.notemanager.entity.Category;
import com.jfagy.notemanager.entity.Note;
import com.jfagy.notemanager.exception.ResourceNotFoundException;
import com.jfagy.notemanager.repository.CategoryRepository;
import com.jfagy.notemanager.repository.NoteRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Provides business logic for managing notes. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoteService {

  private final NoteRepository noteRepository;
  private final CategoryRepository categoryRepository;

  /**
   * Returns all notes.
   *
   * @return the list of notes
   */
  public List<NoteResponse> findAll() {
    return noteRepository.findAll().stream().map(this::toResponse).toList();
  }

  /**
   * Returns a note by its identifier.
   *
   * @param id the note identifier
   * @return the requested note
   * @throws ResourceNotFoundException if the note does not exist
   */
  public NoteResponse findById(Long id) {
    return toResponse(findNote(id));
  }

  /**
   * Returns all notes belonging to the specified category.
   *
   * @param categoryId the category identifier
   * @return the list of notes belonging to the category
   * @throws ResourceNotFoundException if the category does not exist
   */
  public List<NoteResponse> findByCategoryId(Long categoryId) {
    findCategory(categoryId);

    return noteRepository.findAllByCategoryId(categoryId).stream().map(this::toResponse).toList();
  }

  /**
   * Creates a new note in an existing category.
   *
   * @param request the note data
   * @return the created note
   * @throws ResourceNotFoundException if the category does not exist
   */
  @Transactional
  public NoteResponse create(NoteRequest request) {
    Category category = findCategory(request.categoryId());

    Note note = new Note();
    note.setTitle(request.title());
    note.setContent(request.content());
    note.setCategory(category);

    return toResponse(noteRepository.save(note));
  }

  /**
   * Updates an existing note, including its category.
   *
   * @param id the note identifier
   * @param request the updated note data
   * @return the updated note
   * @throws ResourceNotFoundException if the note or category does not exist
   */
  @Transactional
  public NoteResponse update(Long id, NoteRequest request) {
    Note note = findNote(id);
    Category category = findCategory(request.categoryId());

    note.setTitle(request.title());
    note.setContent(request.content());
    note.setCategory(category);

    return toResponse(noteRepository.save(note));
  }

  /**
   * Deletes a note by its identifier.
   *
   * @param id the note identifier
   * @throws ResourceNotFoundException if the note does not exist
   */
  @Transactional
  public void delete(Long id) {
    Note note = findNote(id);
    noteRepository.delete(note);
  }

  /**
   * Retrieves a note entity by its identifier.
   *
   * @param id the note identifier
   * @return the requested note entity
   * @throws ResourceNotFoundException if the note does not exist
   */
  private Note findNote(Long id) {
    return noteRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Note not found with id: " + id));
  }

  /**
   * Retrieves a category entity by its identifier.
   *
   * @param id the category identifier
   * @return the requested category entity
   * @throws ResourceNotFoundException if the category does not exist
   */
  private Category findCategory(Long id) {
    return categoryRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
  }

  /**
   * Converts a note entity into a response DTO.
   *
   * @param note the note entity to convert
   * @return the corresponding note response DTO
   */
  private NoteResponse toResponse(Note note) {
    return new NoteResponse(
        note.getId(),
        note.getTitle(),
        note.getContent(),
        note.getCategory().getId(),
        note.getCategory().getName());
  }
}
