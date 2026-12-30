package com.wtn.monolith.course;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/monolith/courses")
public class CourseModuleController {
    @GetMapping
    public List<Map<String, Object>> list() {
        return List.of(
            Map.of("id", 1, "title", "Spring Boot & Microservices", "credits", 4),
            Map.of("id", 2, "title", "React & Angular Full Stack", "credits", 4)
        );
    }
}
