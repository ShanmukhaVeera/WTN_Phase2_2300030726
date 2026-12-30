package com.wtn.openapi.controller;

import com.wtn.openapi.model.Student;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/students")
@Tag(name = "Students", description = "CRUD operations for Student Management")
public class StudentOpenApiController {

    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(100);

    public StudentOpenApiController() {
        long id1 = seq.incrementAndGet();
        store.put(id1, new Student(id1, "Aarav Sharma", "CSE", "aarav.sharma@wtn.edu", 91.5));
        long id2 = seq.incrementAndGet();
        store.put(id2, new Student(id2, "Priya Nair", "ECE", "priya.nair@wtn.edu", 88.0));
    }

    @GetMapping
    @Operation(summary = "List all students", description = "Retrieves all student records.")
    @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    public List<Student> getAll() { return new ArrayList<>(store.values()); }

    @GetMapping("/{id}")
    @Operation(summary = "Get student by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student found"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Student> getById(@Parameter(description = "Student ID", example = "101") @PathVariable Long id) {
        return Optional.ofNullable(store.get(id)).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new student")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Student created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid student payload")
    })
    public ResponseEntity<Student> create(@RequestBody Student student) {
        long id = seq.incrementAndGet();
        student.setStudentID(id);
        store.put(id, student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing student")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student updated"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Student> update(@PathVariable Long id, @RequestBody Student student) {
        if (!store.containsKey(id)) return ResponseEntity.notFound().build();
        student.setStudentID(id);
        store.put(id, student);
        return ResponseEntity.ok(student);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Student deleted"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return (store.remove(id) != null) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
