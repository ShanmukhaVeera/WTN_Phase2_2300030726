package com.wtn.jpaadv.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentID;
    private String studentName;
    private String email;
    private double marks;

    // One-to-One: Student <-> Address
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    private Address address;

    // Many-to-One side of Department <-> Students
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;

    // Many-to-Many: Students <-> Courses
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "student_courses",
        joinColumns = @JoinColumn(name = "student_id"),
        inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private Set<Course> courses = new HashSet<>();

    public Student() {}
    public Student(String studentName, String email, double marks, Address address, Department department) {
        this.studentName = studentName; this.email = email; this.marks = marks;
        this.address = address; this.department = department;
    }

    public Long getStudentID() { return studentID; }
    public String getStudentName() { return studentName; }
    public String getEmail() { return email; }
    public double getMarks() { return marks; }
    public Address getAddress() { return address; }
    public Department getDepartment() { return department; }
    public Set<Course> getCourses() { return courses; }
}
