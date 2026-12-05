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

import com.jfagy.notemanager.dto.CategoryRequest;
import com.jfagy.notemanager.dto.CategoryResponse;
import com.jfagy.notemanager.exception.ConflictException;
import com.jfagy.notemanager.exception.ResourceNotFoundException;
import com.jfagy.notemanager.service.CategoryService;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    private CategoryResponse categoryResponse;

    @BeforeEach
    void setUp() {
        categoryResponse = new CategoryResponse(
                1L,
                "University",
                "University notes"
        );
    }

    @Test
    void findAllReturnsCategories() throws Exception {
        when(categoryService.findAll())
                .thenReturn(List.of(categoryResponse));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("University"))
                .andExpect(jsonPath("$[0].description").value("University notes"));

        verify(categoryService).findAll();
    }

    @Test
    void findByIdReturnsCategory() throws Exception {
        when(categoryService.findById(1L))
                .thenReturn(categoryResponse);

        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("University"))
                .andExpect(jsonPath("$.description").value("University notes"));

        verify(categoryService).findById(1L);
    }

    @Test
    void findByIdReturnsNotFoundWhenCategoryDoesNotExist() throws Exception {
        when(categoryService.findById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Category not found with id: 99"
                ));

        mockMvc.perform(get("/api/categories/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Category not found with id: 99"));
    }

    @Test
    void createReturnsCreatedCategory() throws Exception {
        CategoryRequest request = new CategoryRequest(
                "University",
                "University notes"
        );

        when(categoryService.create(request))
                .thenReturn(categoryResponse);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "University",
                                    "description": "University notes"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("University"))
                .andExpect(jsonPath("$.description")
                        .value("University notes"));

        verify(categoryService).create(request);
    }

    @Test
    void createReturnsBadRequestWhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "",
                                    "description": "Invalid category"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists());

        verify(categoryService, never()).create(any(CategoryRequest.class));
    }

    @Test
    void createReturnsConflictWhenNameAlreadyExists() throws Exception {
        when(categoryService.create(any(CategoryRequest.class)))
                .thenThrow(new ConflictException(
                        "Category name already exists: University"
                ));

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "University",
                                    "description": "Duplicate category"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail")
                        .value("Category name already exists: University"));
    }

    @Test
    void updateReturnsUpdatedCategory() throws Exception {
        CategoryRequest request = new CategoryRequest(
                "Work",
                "Work notes"
        );

        CategoryResponse updatedResponse = new CategoryResponse(
                1L,
                "Work",
                "Work notes"
        );

        when(categoryService.update(1L, request))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Work",
                                    "description": "Work notes"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Work"))
                .andExpect(jsonPath("$.description").value("Work notes"));

        verify(categoryService).update(1L, request);
    }

    @Test
    void updateReturnsNotFoundWhenCategoryDoesNotExist() throws Exception {
        when(categoryService.update(
                eq(99L),
                any(CategoryRequest.class)
        )).thenThrow(new ResourceNotFoundException(
                "Category not found with id: 99"
        ));

        mockMvc.perform(put("/api/categories/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Work",
                                    "description": "Work notes"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail")
                        .value("Category not found with id: 99"));
    }

    @Test
    void updateReturnsBadRequestWhenNameIsBlank() throws Exception {
        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "",
                                    "description": "Invalid category"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.name").exists());

        verify(categoryService, never()).update(
                eq(1L),
                any(CategoryRequest.class)
        );
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent());

        verify(categoryService).delete(1L);
    }

    @Test
    void deleteReturnsConflictWhenCategoryContainsNotes() throws Exception {
        doThrow(new ConflictException(
                "Category contains notes and cannot be deleted"
        )).when(categoryService).delete(1L);

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail")
                        .value("Category contains notes and cannot be deleted"));
    }

    @Test
    void deleteReturnsNotFoundWhenCategoryDoesNotExist() throws Exception {
        doThrow(new ResourceNotFoundException(
                "Category not found with id: 99"
        )).when(categoryService).delete(99L);

        mockMvc.perform(delete("/api/categories/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail")
                        .value("Category not found with id: 99"));
    }
}
