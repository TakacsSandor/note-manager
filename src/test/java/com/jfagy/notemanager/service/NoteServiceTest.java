package com.jfagy.notemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jfagy.notemanager.dto.NoteRequest;
import com.jfagy.notemanager.dto.NoteResponse;
import com.jfagy.notemanager.entity.Category;
import com.jfagy.notemanager.entity.Note;
import com.jfagy.notemanager.exception.ResourceNotFoundException;
import com.jfagy.notemanager.repository.CategoryRepository;
import com.jfagy.notemanager.repository.NoteRepository;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private NoteService noteService;

    private Category category;
    private Note note;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("University");
        category.setDescription("University notes");

        note = new Note();
        note.setId(1L);
        note.setTitle("Spring Boot");
        note.setContent("Spring Boot learning notes");
        note.setCategory(category);
    }

    @Test
    void findAllReturnsNotes() {
        when(noteRepository.findAll())
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.findAll();

        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().id());
        assertEquals("Spring Boot", result.getFirst().title());
        assertEquals("Spring Boot learning notes", result.getFirst().content());
        assertEquals(1L, result.getFirst().categoryId());
        assertEquals("University", result.getFirst().categoryName());

        verify(noteRepository).findAll();
    }

    @Test
    void findByIdReturnsNote() {
        when(noteRepository.findById(1L))
                .thenReturn(Optional.of(note));

        NoteResponse result = noteService.findById(1L);

        assertEquals(1L, result.id());
        assertEquals("Spring Boot", result.title());
        assertEquals("Spring Boot learning notes", result.content());
        assertEquals(1L, result.categoryId());
        assertEquals("University", result.categoryName());

        verify(noteRepository).findById(1L);
    }

    @Test
    void findByIdThrowsExceptionWhenNoteDoesNotExist() {
        when(noteRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.findById(99L)
        );
    }

    @Test
    void findByCategoryIdReturnsNotes() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(noteRepository.findAllByCategoryId(1L))
                .thenReturn(List.of(note));

        List<NoteResponse> result = noteService.findByCategoryId(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().id());
        assertEquals(1L, result.getFirst().categoryId());
        assertEquals("University", result.getFirst().categoryName());

        verify(categoryRepository).findById(1L);
        verify(noteRepository).findAllByCategoryId(1L);
    }

    @Test
    void findByCategoryIdReturnsEmptyListWhenCategoryHasNoNotes() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(noteRepository.findAllByCategoryId(1L))
                .thenReturn(List.of());

        List<NoteResponse> result = noteService.findByCategoryId(1L);

        assertTrue(result.isEmpty());

        verify(noteRepository).findAllByCategoryId(1L);
    }

    @Test
    void findByCategoryIdThrowsExceptionWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.findByCategoryId(99L)
        );

        verify(noteRepository, never()).findAllByCategoryId(99L);
    }

    @Test
    void createReturnsCreatedNote() {
        NoteRequest request = new NoteRequest(
                "Java",
                "Java learning notes",
                1L
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(noteRepository.save(any(Note.class)))
                .thenAnswer(invocation -> {
                    Note savedNote = invocation.getArgument(0);
                    savedNote.setId(2L);
                    return savedNote;
                });

        NoteResponse result = noteService.create(request);

        assertEquals(2L, result.id());
        assertEquals("Java", result.title());
        assertEquals("Java learning notes", result.content());
        assertEquals(1L, result.categoryId());
        assertEquals("University", result.categoryName());

        verify(noteRepository).save(any(Note.class));
    }

    @Test
    void createThrowsExceptionWhenCategoryDoesNotExist() {
        NoteRequest request = new NoteRequest(
                "Java",
                "Java learning notes",
                99L
        );

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.create(request)
        );

        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void updateReturnsUpdatedNote() {
        Category newCategory = new Category();
        newCategory.setId(2L);
        newCategory.setName("Work");

        NoteRequest request = new NoteRequest(
                "Updated title",
                "Updated content",
                2L
        );

        when(noteRepository.findById(1L))
                .thenReturn(Optional.of(note));

        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(newCategory));

        when(noteRepository.save(note))
                .thenReturn(note);

        NoteResponse result = noteService.update(1L, request);

        assertEquals(1L, result.id());
        assertEquals("Updated title", result.title());
        assertEquals("Updated content", result.content());
        assertEquals(2L, result.categoryId());
        assertEquals("Work", result.categoryName());

        verify(noteRepository).save(note);
    }

    @Test
    void updateThrowsExceptionWhenNoteDoesNotExist() {
        NoteRequest request = new NoteRequest(
                "Updated title",
                "Updated content",
                1L
        );

        when(noteRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.update(99L, request)
        );

        verify(categoryRepository, never()).findById(1L);
        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void updateThrowsExceptionWhenCategoryDoesNotExist() {
        NoteRequest request = new NoteRequest(
                "Updated title",
                "Updated content",
                99L
        );

        when(noteRepository.findById(1L))
                .thenReturn(Optional.of(note));

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.update(1L, request)
        );

        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void deleteRemovesNote() {
        when(noteRepository.findById(1L))
                .thenReturn(Optional.of(note));

        noteService.delete(1L);

        verify(noteRepository).delete(note);
    }

    @Test
    void deleteThrowsExceptionWhenNoteDoesNotExist() {
        when(noteRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> noteService.delete(99L)
        );

        verify(noteRepository, never()).delete(any(Note.class));
    }
}