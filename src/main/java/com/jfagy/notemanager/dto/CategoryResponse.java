package com.jfagy.notemanager.dto;

/**
 * Represents category data returned by the REST API.
 *
 * @param id the category identifier
 * @param name the category name
 * @param description the category description
 */
public record CategoryResponse(Long id, String name, String description) {}
