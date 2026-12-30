package com.wtn.testing;

import com.wtn.testing.exception.StudentNotFoundException;
import com.wtn.testing.model.Student;
import com.wtn.testing.repository.StudentRepository;
import com.wtn.testing.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student sample;

    @BeforeEach
    void setUp() {
        sample = new Student(101L, "Aarav Sharma", "CSE", "aarav@wtn.edu", 90.0);
    }

    @Test
    @DisplayName("1. Create student returns saved student")
    void shouldCreateStudent() {
        when(studentRepository.save(sample)).thenReturn(sample);
        Student created = studentService.createStudent(sample);
        assertNotNull(created);
        assertEquals("Aarav Sharma", created.getStudentName());
        verify(studentRepository, times(1)).save(sample);
    }

    @Test
    @DisplayName("2. Retrieve student by ID succeeds")
    void shouldRetrieveStudentById() {
        when(studentRepository.findById(101L)).thenReturn(Optional.of(sample));
        Student found = studentService.getStudentById(101L);
        assertEquals(90.0, found.getMarks());
        verify(studentRepository).findById(101L);
    }

    @Test
    @DisplayName("3. Retrieving missing student throws StudentNotFoundException")
    void shouldThrowWhenStudentNotFound() {
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(999L));
        verify(studentRepository).findById(999L);
    }

    @Test
    @DisplayName("4. Delete existing student invokes deleteById")
    void shouldDeleteStudent() {
        when(studentRepository.existsById(101L)).thenReturn(true);
        studentService.deleteStudent(101L);
        verify(studentRepository).deleteById(101L);
    }

    @Test
    @DisplayName("5. Delete missing student throws and skips deleteById")
    void shouldNotDeleteMissingStudent() {
        when(studentRepository.existsById(500L)).thenReturn(false);
        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(500L));
        verify(studentRepository, never()).deleteById(500L);
    }
}
