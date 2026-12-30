package com.wtn.jpaadv.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private int credits;

    @ManyToMany(mappedBy = "courses")
    @JsonIgnore
    private Set<Student> students = new HashSet<>();

    public Course() {}
    public Course(String title, int credits) { this.title = title; this.credits = credits; }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public Set<Student> getStudents() { return students; }
}
