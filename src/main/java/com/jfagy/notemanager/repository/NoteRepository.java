package com.jfagy.notemanager.repository;

import com.jfagy.notemanager.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findAllByCategoryId(Long categoryId);

    boolean existsByCategoryId(Long categoryId);
}
