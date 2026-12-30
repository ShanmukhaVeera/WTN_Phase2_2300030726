package com.wtn.monolith.student;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/monolith/students")
public class StudentModuleController {
    @GetMapping
    public List<Map<String, Object>> list() {
        return List.of(
            Map.of("id", 101, "name", "Aarav Sharma", "department", "CSE", "courseId", 1),
            Map.of("id", 102, "name", "Priya Nair", "department", "ECE", "courseId", 2)
        );
    }
}
