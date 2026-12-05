package com.jfagy.notemanager.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jfagy.notemanager.dto.NoteRequest;
import com.jfagy.notemanager.dto.NoteResponse;
import com.jfagy.notemanager.exception.ResourceNotFoundException;
import com.jfagy.notemanager.service.NoteService;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(NoteController.class)
class NoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NoteService noteService;

    private NoteResponse noteResponse;

    @BeforeEach
    void setUp() {
        noteResponse = new NoteResponse(
                1L,
                "Spring Boot",
                "Spring Boot learning notes",
                1L,
                "University"
        );
    }

    @Test
    void findAllReturnsNotes() throws Exception {
        when(noteService.findAll())
                .thenReturn(List.of(noteResponse));

        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Spring Boot"))
                .andExpect(jsonPath("$[0].content").value("Spring Boot learning notes"))
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].categoryName").value("University"));

        verify(noteService).findAll();
    }

    @Test
    void findAllReturnsNotesFilteredByCategory() throws Exception {
        when(noteService.findByCategoryId(1L))
                .thenReturn(List.of(noteResponse));

        mockMvc.perform(get("/api/notes")
                        .param("categoryId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].categoryName").value("University"));

        verify(noteService).findByCategoryId(1L);
        verify(noteService, never()).findAll();
    }

    @Test
    void findAllReturnsEmptyListWhenCategoryHasNoNotes() throws Exception {
        when(noteService.findByCategoryId(2L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/notes")
                        .param("categoryId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(noteService).findByCategoryId(2L);
    }

    @Test
    void findAllReturnsNotFoundWhenCategoryDoesNotExist() throws Exception {
        when(noteService.findByCategoryId(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Category not found with id: 99"
                ));

        mockMvc.perform(get("/api/notes")
                        .param("categoryId", "99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Category not found with id: 99"));
    }

    @Test
    void findByIdReturnsNote() throws Exception {
        when(noteService.findById(1L))
                .thenReturn(noteResponse);

        mockMvc.perform(get("/api/notes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Spring Boot"))
                .andExpect(jsonPath("$.content").value("Spring Boot learning notes"))
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.categoryName").value("University"));

        verify(noteService).findById(1L);
    }

    @Test
    void findByIdReturnsNotFoundWhenNoteDoesNotExist() throws Exception {
        when(noteService.findById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Note not found with id: 99"
                ));

        mockMvc.perform(get("/api/notes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Note not found with id: 99"));
    }

    @Test
    void createReturnsCreatedNote() throws Exception {
        NoteRequest request = new NoteRequest(
                "Spring Boot",
                "Spring Boot learning notes",
                1L
        );

        when(noteService.create(request))
                .thenReturn(noteResponse);

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Spring Boot",
                                    "content": "Spring Boot learning notes",
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Spring Boot"))
                .andExpect(jsonPath("$.content").value("Spring Boot learning notes"))
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.categoryName").value("University"));

        verify(noteService).create(request);
    }

    @Test
    void createReturnsBadRequestWhenTitleIsBlank() throws Exception {
        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "content": "Learning notes",
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.title").exists());

        verify(noteService, never())
                .create(any(NoteRequest.class));
    }

    @Test
    void createReturnsBadRequestWhenContentIsBlank() throws Exception {
        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Spring Boot",
                                    "content": "",
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.content").exists());

        verify(noteService, never())
                .create(any(NoteRequest.class));
    }

    @Test
    void createReturnsBadRequestWhenCategoryIdIsMissing() throws Exception {
        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Spring Boot",
                                    "content": "Learning notes"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.categoryId").exists());

        verify(noteService, never())
                .create(any(NoteRequest.class));
    }

    @Test
    void createReturnsBadRequestWhenCategoryIdIsNegative() throws Exception {
        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Spring Boot",
                                    "content": "Learning notes",
                                    "categoryId": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.categoryId").exists());

        verify(noteService, never())
                .create(any(NoteRequest.class));
    }

    @Test
    void createReturnsNotFoundWhenCategoryDoesNotExist() throws Exception {
        when(noteService.create(any(NoteRequest.class)))
                .thenThrow(new ResourceNotFoundException(
                        "Category not found with id: 99"
                ));

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Spring Boot",
                                    "content": "Learning notes",
                                    "categoryId": 99
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Category not found with id: 99"));
    }

    @Test
    void updateReturnsUpdatedNote() throws Exception {
        NoteRequest request = new NoteRequest(
                "Updated title",
                "Updated content",
                2L
        );

        NoteResponse updatedResponse = new NoteResponse(
                1L,
                "Updated title",
                "Updated content",
                2L,
                "Work"
        );

        when(noteService.update(1L, request))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/notes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Updated title",
                                    "content": "Updated content",
                                    "categoryId": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.content").value("Updated content"))
                .andExpect(jsonPath("$.categoryId").value(2))
                .andExpect(jsonPath("$.categoryName").value("Work"));

        verify(noteService).update(1L, request);
    }

    @Test
    void updateReturnsNotFoundWhenNoteDoesNotExist() throws Exception {
        when(noteService.update(
                eq(99L),
                any(NoteRequest.class)
        )).thenThrow(new ResourceNotFoundException(
                "Note not found with id: 99"
        ));

        mockMvc.perform(put("/api/notes/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Updated title",
                                    "content": "Updated content",
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Note not found with id: 99"));
    }

    @Test
    void updateReturnsNotFoundWhenCategoryDoesNotExist() throws Exception {
        when(noteService.update(
                eq(1L),
                any(NoteRequest.class)
        )).thenThrow(new ResourceNotFoundException(
                "Category not found with id: 99"
        ));

        mockMvc.perform(put("/api/notes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Updated title",
                                    "content": "Updated content",
                                    "categoryId": 99
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Category not found with id: 99"));
    }

    @Test
    void updateReturnsBadRequestWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(put("/api/notes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "content": "",
                                    "categoryId": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.content").exists())
                .andExpect(jsonPath("$.errors.categoryId").exists());

        verify(noteService, never()).update(
                eq(1L),
                any(NoteRequest.class)
        );
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/notes/1"))
                .andExpect(status().isNoContent());

        verify(noteService).delete(1L);
    }

    @Test
    void deleteReturnsNotFoundWhenNoteDoesNotExist() throws Exception {
        doThrow(new ResourceNotFoundException(
                "Note not found with id: 99"
        )).when(noteService).delete(99L);

        mockMvc.perform(delete("/api/notes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Note not found with id: 99"));
    }
}
