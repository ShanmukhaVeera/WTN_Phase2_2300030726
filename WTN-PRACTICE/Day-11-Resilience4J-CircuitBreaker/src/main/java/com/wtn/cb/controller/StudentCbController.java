package com.wtn.cb.controller;

import com.wtn.cb.service.CourseIntegrationService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentCbController {
    private final CourseIntegrationService service;
    public StudentCbController(CourseIntegrationService service) { this.service = service; }

    @GetMapping("/course/{id}")
    public Map<String, Object> getCourse(@PathVariable Long id,
                                         @RequestParam(defaultValue = "false") boolean fail) {
        return service.fetchCourseDetails(id, fail);
    }
}
