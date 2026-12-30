package com.wtn.testing.repository;

import com.wtn.testing.model.Student;
import java.util.*;

public interface StudentRepository {
    Student save(Student student);
    Optional<Student> findById(Long id);
    List<Student> findAll();
    boolean existsById(Long id);
    void deleteById(Long id);
}
