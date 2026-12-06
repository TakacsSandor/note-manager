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
    @NotBlank(message = "Name must not be blank")
        @Size(max = 255, message = "Name must not exceed 255 characters")
        String name,
    @Size(max = 255, message = "Description must not exceed 255 characters") String description) {}
