package com.wtn.jpaadv.controller;

import com.wtn.jpaadv.entity.Student;
import com.wtn.jpaadv.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v2/students")
public class AdvancedStudentController {

    private final StudentRepository repo;

    public AdvancedStudentController(StudentRepository repo) { this.repo = repo; }

    @GetMapping("/paged")
    public Page<Student> getPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(defaultValue = "studentName") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {
        Sort sort = dir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        return repo.findAll(PageRequest.of(page, size, sort));
    }

    @GetMapping("/department/{dept}")
    public Page<Student> byDepartment(
            @PathVariable String dept,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return repo.findByDepartment_Name(dept, PageRequest.of(page, size, Sort.by("marks").descending()));
    }

    @GetMapping("/marks-range")
    public List<Student> byRange(@RequestParam double min, @RequestParam double max) {
        return repo.findStudentsInMarksRange(min, max);
    }

    @GetMapping("/course/{title}")
    public List<Student> byCourse(@PathVariable String title) {
        return repo.findStudentsEnrolledInCourse(title);
    }

    @GetMapping("/stats/departments")
    public List<Map<String, Object>> departmentStats() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] row : repo.getDepartmentStatistics()) {
            out.add(Map.of("department", row[0], "studentCount", row[1], "avgMarks", row[2]));
        }
        return out;
    }
}
