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
    @NotBlank @Size(max = 255) String title,
    @NotBlank String content,
    @NotNull @Positive Long categoryId) {}
