package com.jfagy.notemanager.dto;

/**
 * Represents note data returned by the REST API.
 *
 * @param id the note identifier
 * @param title the note title
 * @param content the note content
 * @param categoryId the identifier of the associated category
 * @param categoryName the name of the associated category
 */
public record NoteResponse(
    Long id, String title, String content, Long categoryId, String categoryName) {}
