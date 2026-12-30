package com.wtn.openapi.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student record representation")
public class Student {
    @Schema(description = "Unique student identifier", example = "101")
    private Long studentID;
    @Schema(description = "Full name of the student", example = "Aarav Sharma")
    private String studentName;
    @Schema(description = "Academic department code", example = "CSE")
    private String department;
    @Schema(description = "Institutional email address", example = "aarav.sharma@wtn.edu")
    private String email;
    @Schema(description = "Marks obtained (0 - 100)", example = "91.5")
    private double marks;

    public Student() {}
    public Student(Long studentID, String studentName, String department, String email, double marks) {
        this.studentID = studentID; this.studentName = studentName;
        this.department = department; this.email = email; this.marks = marks;
    }
    public Long getStudentID() { return studentID; }
    public void setStudentID(Long studentID) { this.studentID = studentID; }
    public String getStudentName() { return studentName; }
    public String getDepartment() { return department; }
    public String getEmail() { return email; }
    public double getMarks() { return marks; }
}
