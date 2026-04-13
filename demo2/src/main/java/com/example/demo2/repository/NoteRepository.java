package com.example.demo2.repository;

import com.example.demo2.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    // Hàm này sẽ tự động sinh ra câu SQL: 
    // SELECT * FROM notes WHERE notable_type = ? AND notable_id = ? ORDER BY created_date DESC
    List<Note> findByNotableTypeAndNotableIdOrderByCreatedDateDesc(String notableType, Long notableId);
    
}