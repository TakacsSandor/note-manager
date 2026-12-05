package com.jfagy.notemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jfagy.notemanager.dto.CategoryRequest;
import com.jfagy.notemanager.dto.CategoryResponse;
import com.jfagy.notemanager.entity.Category;
import com.jfagy.notemanager.exception.ConflictException;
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
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("University");
        category.setDescription("University notes");
    }

    @Test
    void findAllReturnsCategories() {
        when(categoryRepository.findAll())
                .thenReturn(List.of(category));

        List<CategoryResponse> result = categoryService.findAll();

        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().id());
        assertEquals("University", result.getFirst().name());
        assertEquals("University notes", result.getFirst().description());

        verify(categoryRepository).findAll();
    }

    @Test
    void findByIdReturnsCategory() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        CategoryResponse result = categoryService.findById(1L);

        assertEquals(1L, result.id());
        assertEquals("University", result.name());
        assertEquals("University notes", result.description());

        verify(categoryRepository).findById(1L);
    }

    @Test
    void findByIdThrowsExceptionWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.findById(99L)
        );
    }

    @Test
    void createReturnsCreatedCategory() {
        CategoryRequest request = new CategoryRequest(
                "University",
                "University notes"
        );

        when(categoryRepository.existsByName("University"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> {
                    Category savedCategory = invocation.getArgument(0);
                    savedCategory.setId(1L);
                    return savedCategory;
                });

        CategoryResponse result = categoryService.create(request);

        assertEquals(1L, result.id());
        assertEquals("University", result.name());
        assertEquals("University notes", result.description());

        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createThrowsExceptionWhenNameAlreadyExists() {
        CategoryRequest request = new CategoryRequest(
                "University",
                "Duplicate category"
        );

        when(categoryRepository.existsByName("University"))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> categoryService.create(request)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateReturnsUpdatedCategory() {
        CategoryRequest request = new CategoryRequest(
                "Work",
                "Work notes"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByName("Work"))
                .thenReturn(false);

        when(categoryRepository.save(category))
                .thenReturn(category);

        CategoryResponse result = categoryService.update(1L, request);

        assertEquals(1L, result.id());
        assertEquals("Work", result.name());
        assertEquals("Work notes", result.description());

        verify(categoryRepository).save(category);
    }

    @Test
    void updateAllowsUnchangedName() {
        CategoryRequest request = new CategoryRequest(
                "University",
                "Updated description"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.save(category))
                .thenReturn(category);

        CategoryResponse result = categoryService.update(1L, request);

        assertEquals("University", result.name());
        assertEquals("Updated description", result.description());

        verify(categoryRepository, never()).existsByName("University");
        verify(categoryRepository).save(category);
    }

    @Test
    void updateThrowsExceptionWhenNameAlreadyExists() {
        CategoryRequest request = new CategoryRequest(
                "Work",
                "Work notes"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByName("Work"))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> categoryService.update(1L, request)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateThrowsExceptionWhenCategoryDoesNotExist() {
        CategoryRequest request = new CategoryRequest(
                "Work",
                "Work notes"
        );

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.update(99L, request)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void deleteRemovesCategoryWithoutNotes() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(noteRepository.existsByCategoryId(1L))
                .thenReturn(false);

        categoryService.delete(1L);

        verify(categoryRepository).delete(category);
    }

    @Test
    void deleteThrowsExceptionWhenCategoryContainsNotes() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(noteRepository.existsByCategoryId(1L))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> categoryService.delete(1L)
        );

        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    void deleteThrowsExceptionWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.delete(99L)
        );

        verify(categoryRepository, never()).delete(any(Category.class));
    }
}