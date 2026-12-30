package com.wtn.student.controller;

import com.wtn.student.entity.Student;
import com.wtn.student.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentJpaController {

    private final StudentRepository repo;

    public StudentJpaController(StudentRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<Student> save(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(student));
    }

    @GetMapping
    public List<Student> findAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> findById(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/department/{dept}")
    public List<Student> findByDepartment(@PathVariable String dept) {
        return repo.findByDepartment(dept);
    }

    @GetMapping("/name/{name}")
    public List<Student> findByStudentName(@PathVariable String name) {
        return repo.findByStudentName(name);
    }

    @GetMapping("/marks/above/{marks}")
    public List<Student> findByMarksGreaterThan(@PathVariable double marks) {
        return repo.findByMarksGreaterThan(marks);
    }
}
