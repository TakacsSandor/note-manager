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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoteService {

    private final NoteRepository noteRepository;
    private final CategoryRepository categoryRepository;

    public List<NoteResponse> findAll() {
        return noteRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public NoteResponse findById(Long id) {
        return toResponse(findNote(id));
    }

    public List<NoteResponse> findByCategoryId(Long categoryId) {
        findCategory(categoryId);

        return noteRepository.findAllByCategoryId(categoryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public NoteResponse create(NoteRequest request) {
        Category category = findCategory(request.categoryId());

        Note note = new Note();
        note.setTitle(request.title());
        note.setContent(request.content());
        note.setCategory(category);

        return toResponse(noteRepository.save(note));
    }

    @Transactional
    public NoteResponse update(Long id, NoteRequest request) {
        Note note = findNote(id);
        Category category = findCategory(request.categoryId());

        note.setTitle(request.title());
        note.setContent(request.content());
        note.setCategory(category);

        return toResponse(noteRepository.save(note));
    }

    @Transactional
    public void delete(Long id) {
        Note note = findNote(id);
        noteRepository.delete(note);
    }

    private Note findNote(Long id){
        return noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found with id: " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private NoteResponse toResponse(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getCategory().getId(),
                note.getCategory().getName()
        );
    }

}
