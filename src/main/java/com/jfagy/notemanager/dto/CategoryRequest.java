package com.jfagy.notemanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Contains the data required to create or update a category.
 *
 * @param name the category name
 * @param description the optional category description
 */
public record CategoryRequest(
    @NotBlank @Size(max = 255) String name, @Size(max = 255) String description) {}
