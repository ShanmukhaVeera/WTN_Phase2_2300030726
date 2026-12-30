package com.wtn.student.controller;

import com.wtn.student.model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(100);

    public StudentController() {
        saveInitial("Aarav Sharma", "CSE", "aarav.sharma@wtn.edu", 89.5);
        saveInitial("Priya Nair", "ECE", "priya.nair@wtn.edu", 92.0);
        saveInitial("Rohan Verma", "IT", "rohan.verma@wtn.edu", 78.0);
    }

    private void saveInitial(String name, String dept, String email, double marks) {
        long id = idGen.incrementAndGet();
        store.put(id, new Student(id, name, dept, email, marks));
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(new ArrayList<>(store.values()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Student student = store.get(id);
        return (student != null) ? ResponseEntity.ok(student) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        long id = (student.getStudentID() != null) ? student.getStudentID() : idGen.incrementAndGet();
        student.setStudentID(id);
        store.put(id, student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student updated) {
        if (!store.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }
        updated.setStudentID(id);
        store.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteStudent(@PathVariable Long id) {
        Student removed = store.remove(id);
        if (removed == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("message", "Student deleted successfully", "studentID", id));
    }
}
