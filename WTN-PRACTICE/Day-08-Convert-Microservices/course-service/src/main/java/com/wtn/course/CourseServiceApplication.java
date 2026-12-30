package com.wtn.course;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SpringBootApplication
public class CourseServiceApplication {
    public static void main(String[] args) { SpringApplication.run(CourseServiceApplication.class, args); }
}

@RestController
@RequestMapping("/courses")
class CourseController {
    private final List<Map<String, Object>> courses = new ArrayList<>(List.of(
        Map.of("courseId", 1L, "title", "Spring Boot Microservices", "credits", 4, "faculty", "Dr. K. Rao"),
        Map.of("courseId", 2L, "title", "Full Stack React & Angular", "credits", 4, "faculty", "Prof. S. Menon")
    ));
    @GetMapping public List<Map<String, Object>> all() { return courses; }
    @GetMapping("/{id}") public Map<String, Object> one(@PathVariable Long id) {
        return courses.stream().filter(c -> c.get("courseId").equals(id)).findFirst().orElseThrow();
    }
    @PostMapping public Map<String, Object> create(@RequestBody Map<String, Object> c) { courses.add(c); return c; }
}
