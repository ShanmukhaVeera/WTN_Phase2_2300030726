package com.wtn.jpaadv.repository;

import com.wtn.jpaadv.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // Pagination + filter by department
    Page<Student> findByDepartment_Name(String deptName, Pageable pageable);

    // Custom JPQL queries (Exercise 3)
    @Query("SELECT s FROM Student s WHERE s.marks BETWEEN :min AND :max ORDER BY s.marks DESC")
    List<Student> findStudentsInMarksRange(@Param("min") double min, @Param("max") double max);

    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.title = :courseTitle")
    List<Student> findStudentsEnrolledInCourse(@Param("courseTitle") String courseTitle);

    @Query("SELECT s.department.name, COUNT(s), AVG(s.marks) FROM Student s GROUP BY s.department.name")
    List<Object[]> getDepartmentStatistics();

    @Query("SELECT s FROM Student s WHERE LOWER(s.address.city) = LOWER(:city)")
    List<Student> findByCity(@Param("city") String city);
}
