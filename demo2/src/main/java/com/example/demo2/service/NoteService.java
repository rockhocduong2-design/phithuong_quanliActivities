package com.example.demo2.service;

import com.example.demo2.model.Note;
import com.example.demo2.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {

    @Autowired
    private NoteRepository noteRepository;

    // Hàm lấy danh sách Ghi chú
    public List<Note> getNotesForEntity(String type, Long id) {
        return noteRepository.findByNotableTypeAndNotableIdOrderByCreatedDateDesc(type, id);
    }

    // Hàm lưu Ghi chú
    public Note saveNote(Note note) {
        return noteRepository.save(note);
    }
}