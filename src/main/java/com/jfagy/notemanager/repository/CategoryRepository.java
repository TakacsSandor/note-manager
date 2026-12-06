package com.jfagy.notemanager.repository;

import com.jfagy.notemanager.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/** Provides database access operations for categories. */
public interface CategoryRepository extends JpaRepository<Category, Long> {

  /**
   * Checks whether a category with the specified name exists.
   *
   * @param name the category name
   * @return true if the category exists, false otherwise
   */
  boolean existsByName(String name);
}
