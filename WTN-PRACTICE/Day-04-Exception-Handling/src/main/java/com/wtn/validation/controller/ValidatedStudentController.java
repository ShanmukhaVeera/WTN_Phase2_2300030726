package com.wtn.validation.controller;

import com.wtn.validation.dto.StudentRequest;
import com.wtn.validation.exception.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/students")
public class ValidatedStudentController {
    private final Map<Long, StudentRequest> db = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(100);

    public ValidatedStudentController() {
        long id = seq.incrementAndGet();
        db.put(id, new StudentRequest(id, "Aarav Sharma", "CSE", "aarav@wtn.edu", 91.0));
    }

    @GetMapping("/{id}")
    public StudentRequest getById(@PathVariable Long id) {
        StudentRequest s = db.get(id);
        if (s == null) throw new StudentNotFoundException("Student not found with ID: " + id);
        return s;
    }

    @PostMapping
    public ResponseEntity<StudentRequest> create(@Valid @RequestBody StudentRequest req) {
        boolean exists = db.values().stream().anyMatch(s -> s.getEmail().equalsIgnoreCase(req.getEmail()));
        if (exists) throw new DuplicateStudentException("Student already exists with email: " + req.getEmail());
        if (req.getMarks() < 0 || req.getMarks() > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100, got: " + req.getMarks());
        }
        long id = seq.incrementAndGet();
        req.setStudentID(id);
        db.put(id, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(req);
    }

    @PatchMapping("/{id}/marks")
    public StudentRequest updateMarks(@PathVariable Long id, @RequestParam double marks) {
        StudentRequest s = getById(id);
        if (marks < 0 || marks > 100) {
            throw new InvalidMarksException("Invalid marks " + marks + ". Allowed range is 0-100.");
        }
        s.setMarks(marks);
        return s;
    }
}
