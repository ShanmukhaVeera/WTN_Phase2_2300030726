package com.wtn.student.controller;

import com.wtn.student.client.CourseClient;
import com.wtn.student.client.MarksClient;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/students")
public class StudentProfileController {
    private final CourseClient courseClient;
    private final MarksClient marksClient;

    public StudentProfileController(CourseClient courseClient, MarksClient marksClient) {
        this.courseClient = courseClient;
        this.marksClient = marksClient;
    }

    @GetMapping("/{id}/full-profile")
    public Map<String, Object> fullProfile(@PathVariable Long id) {
        Map<String, Object> course = courseClient.getCourseById(1L);
        List<Map<String, Object>> marks = marksClient.getMarksByStudent(id);
        return Map.of(
            "studentId", id,
            "studentName", "Aarav Sharma",
            "enrolledCourse", course,
            "marks", marks,
            "discovery", "Eureka + Spring Cloud LoadBalancer + OpenFeign"
        );
    }
}
