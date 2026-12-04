package com.jfagy.notemanager.dto;

public record NoteResponse(

        Long id,
        String title,
        String content,
        Long categoryId,
        String categoryName
) {
}
