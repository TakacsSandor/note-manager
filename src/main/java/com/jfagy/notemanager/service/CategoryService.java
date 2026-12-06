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

/** Provides business logic for managing note categories. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

  private final CategoryRepository categoryRepository;
  private final NoteRepository noteRepository;

  /**
   * Returns all categories.
   *
   * @return the list of categories
   */
  public List<CategoryResponse> findAll() {
    return categoryRepository.findAll().stream().map(this::toResponse).toList();
  }

  /**
   * Returns a category by its identifier.
   *
   * @param id the category identifier
   * @return the requested category
   * @throws ResourceNotFoundException if the category does not exist
   */
  public CategoryResponse findById(Long id) {
    return toResponse(findCategory(id));
  }

  /**
   * Creates a new category with a unique name.
   *
   * @param request the category data
   * @return the created category
   * @throws ConflictException if the category name already exists
   */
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

  /**
   * Updates an existing category while ensuring name uniqueness.
   *
   * @param id the category identifier
   * @param request the updated category data
   * @return the updated category
   * @throws ResourceNotFoundException if the category does not exist
   * @throws ConflictException if another category has the requested name
   */
  @Transactional
  public CategoryResponse update(Long id, CategoryRequest request) {
    Category category = findCategory(id);

    if (!category.getName().equals(request.name())
        && categoryRepository.existsByName(request.name())) {

      throw new ConflictException("Category name already exists: " + request.name());
    }

    category.setName(request.name());
    category.setDescription(request.description());

    return toResponse(categoryRepository.save(category));
  }

  /**
   * Deletes a category if it does not contain any notes.
   *
   * @param id the category identifier
   * @throws ResourceNotFoundException if the category does not exist
   * @throws ConflictException if the category contains notes
   */
  @Transactional
  public void delete(Long id) {
    Category category = findCategory(id);

    if (noteRepository.existsByCategoryId(id)) {
      throw new ConflictException("Category contains notes and cannot be deleted");
    }

    categoryRepository.delete(category);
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
   * Converts a category entity into a response DTO.
   *
   * @param category the category entity to convert
   * @return the corresponding category response DTO
   */
  private CategoryResponse toResponse(Category category) {
    return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
  }
}
