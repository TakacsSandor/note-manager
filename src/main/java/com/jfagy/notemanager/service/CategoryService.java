package com.jfagy.notemanager.service;

import com.jfagy.notemanager.dto.CategoryRequest;
import com.jfagy.notemanager.dto.CategoryResponse;
import com.jfagy.notemanager.entity.Category;
import com.jfagy.notemanager.exception.ConflictException;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final NoteRepository noteRepository;

    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoryResponse findById(Long id) {
        return toResponse(findCategory(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new ConflictException("Category name already exists: " + request.name());
        }

        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findCategory(id);

        if (!category.getName().equals(request.name()) &&
                categoryRepository.existsByName(request.name())) {

            throw new ConflictException("Category name already exists: " + request.name());
        }

        category.setName(request.name());
        category.setDescription(request.description());

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id ) {
        Category category = findCategory(id);

        if (noteRepository.existsByCategoryId(id)) {
            throw new ConflictException("Category contains notes and cannot be deleted");
        }

        categoryRepository.delete(category);
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}
