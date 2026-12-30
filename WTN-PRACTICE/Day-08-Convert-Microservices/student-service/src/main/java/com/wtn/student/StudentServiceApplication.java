package com.wtn.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@SpringBootApplication
public class StudentServiceApplication {
    public static void main(String[] args) { SpringApplication.run(StudentServiceApplication.class, args); }
}

@RestController
@RequestMapping("/students")
class StudentController {
    private final Map<Long, Map<String, Object>> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(100);
    public StudentController() {
        long id = seq.incrementAndGet();
        store.put(id, Map.of("studentId", id, "name", "Aarav Sharma", "department", "CSE", "email", "aarav@wtn.edu"));
    }
    @GetMapping public Collection<Map<String, Object>> all() { return store.values(); }
    @GetMapping("/{id}") public Map<String, Object> one(@PathVariable Long id) { return store.get(id); }
    @PostMapping public Map<String, Object> create(@RequestBody Map<String, Object> body) {
        long id = seq.incrementAndGet();
        Map<String, Object> rec = new LinkedHashMap<>(body);
        rec.put("studentId", id);
        store.put(id, rec);
        return rec;
    }
}
