package com.wtn.capstone.course;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/courses")
public class CourseController {
    @GetMapping
    public List<Map<String, Object>> list() {
        return List.of(
            Map.of("courseId", 1, "code", "CS401", "title", "Spring Boot & Microservices", "credits", 4),
            Map.of("courseId", 2, "code", "CS402", "title", "React & Angular Full Stack", "credits", 4),
            Map.of("courseId", 3, "code", "CS403", "title", "Apache Kafka & Event-Driven Design", "credits", 3)
        );
    }
}
