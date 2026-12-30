package com.wtn.monolith.department;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/monolith/departments")
public class DepartmentModuleController {
    @GetMapping
    public List<Map<String, Object>> list() {
        return List.of(
            Map.of("code", "CSE", "name", "Computer Science & Engineering", "hod", "Dr. K. Rao"),
            Map.of("code", "ECE", "name", "Electronics & Communication", "hod", "Dr. M. Iyer")
        );
    }
}
