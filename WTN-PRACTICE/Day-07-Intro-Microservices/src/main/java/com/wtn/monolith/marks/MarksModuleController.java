package com.wtn.monolith.marks;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/monolith/marks")
public class MarksModuleController {
    @GetMapping
    public List<Map<String, Object>> list() {
        return List.of(
            Map.of("studentId", 101, "courseId", 1, "score", 92, "grade", "A+"),
            Map.of("studentId", 102, "courseId", 2, "score", 88, "grade", "A")
        );
    }
}
