package com.jfagy.notemanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Contains the data required to create or update a note.
 *
 * @param title the note title
 * @param content the note content
 * @param categoryId the identifier of the associated category
 */
public record NoteRequest(
    @NotBlank(message = "Title must not be blank")
        @Size(max = 255, message = "Title must not exceed 255 characters")
        String title,
    @NotBlank(message = "Content must not be blank") String content,
    @NotNull(message = "Category ID must not be null")
        @Positive(message = "Category ID must be positive")
        Long categoryId) {}
