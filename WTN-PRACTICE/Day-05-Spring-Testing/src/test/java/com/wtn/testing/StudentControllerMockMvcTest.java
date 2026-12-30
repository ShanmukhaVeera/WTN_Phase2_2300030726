package com.wtn.testing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wtn.testing.controller.StudentController;
import com.wtn.testing.exception.StudentNotFoundException;
import com.wtn.testing.model.Student;
import com.wtn.testing.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerMockMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper mapper;
    @MockBean private StudentService studentService;

    @Test
    void getAllStudents_returns200() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of(
                new Student(101L, "Aarav Sharma", "CSE", "aarav@wtn.edu", 90.0)));
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Aarav Sharma"));
    }

    @Test
    void createStudent_returns201() throws Exception {
        Student s = new Student(102L, "Priya Nair", "ECE", "priya@wtn.edu", 92.5);
        when(studentService.createStudent(any(Student.class))).thenReturn(s);
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(s)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.department").value("ECE"));
    }

    @Test
    void getMissingStudent_returns404() throws Exception {
        when(studentService.getStudentById(999L))
                .thenThrow(new StudentNotFoundException("Student not found: 999"));
        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound());
    }
}
