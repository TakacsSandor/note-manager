package com.jfagy.notemanager.controller;

import com.jfagy.notemanager.dto.CategoryRequest;
import com.jfagy.notemanager.dto.CategoryResponse;
import com.jfagy.notemanager.service.CategoryService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for managing note categories. */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

  private final CategoryService categoryService;

  /**
   * Returns all categories.
   *
   * @return the list of categories
   */
  @GetMapping
  public List<CategoryResponse> findAll() {
    return categoryService.findAll();
  }

  /**
   * Returns a category by its identifier.
   *
   * @param id the category identifier
   * @return the requested category
   */
  @GetMapping("/{id}")
  public CategoryResponse findById(@PathVariable Long id) {
    return categoryService.findById(id);
  }

  /**
   * Creates a new category.
   *
   * @param request the category data
   * @return the created category
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CategoryResponse create(@Valid @RequestBody CategoryRequest request) {
    return categoryService.create(request);
  }

  /**
   * Updates an existing category.
   *
   * @param id the category identifier
   * @param request the updated category data
   * @return the updated category
   */
  @PutMapping("/{id}")
  public CategoryResponse update(
      @PathVariable Long id, @Valid @RequestBody CategoryRequest request) {

    return categoryService.update(id, request);
  }

  /**
   * Deletes a category by its identifier.
   *
   * @param id the category identifier
   */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    categoryService.delete(id);
  }
}
