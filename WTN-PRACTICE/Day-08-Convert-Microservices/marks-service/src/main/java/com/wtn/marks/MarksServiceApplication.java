package com.wtn.marks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SpringBootApplication
public class MarksServiceApplication {
    public static void main(String[] args) { SpringApplication.run(MarksServiceApplication.class, args); }
}

@RestController
@RequestMapping("/marks")
class MarksController {
    private final List<Map<String, Object>> records = new ArrayList<>(List.of(
        Map.of("markId", 1L, "studentId", 101L, "courseId", 1L, "score", 92, "grade", "A+"),
        Map.of("markId", 2L, "studentId", 102L, "courseId", 2L, "score", 86, "grade", "A")
    ));
    @GetMapping public List<Map<String, Object>> all() { return records; }
    @GetMapping("/student/{studentId}") public List<Map<String, Object>> byStudent(@PathVariable Long studentId) {
        return records.stream().filter(r -> r.get("studentId").equals(studentId)).toList();
    }
    @PostMapping public Map<String, Object> add(@RequestBody Map<String, Object> m) { records.add(m); return m; }
}
