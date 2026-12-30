package com.wtn.testing.model;

public class Student {
    private Long studentID;
    private String studentName;
    private String department;
    private String email;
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
