package com.wtn.student.model;

public class Student {
    private Long studentID;
    private String studentName;
    private String department;
    private String email;
    private double marks;

    public Student() {}

    public Student(Long studentID, String studentName, String department, String email, double marks) {
        this.studentID = studentID;
        this.studentName = studentName;
        this.department = department;
        this.email = email;
        this.marks = marks;
    }

    public Long getStudentID() { return studentID; }
    public void setStudentID(Long studentID) { this.studentID = studentID; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }

    @Override
    public String toString() {
        return "Student{studentID=" + studentID + ", studentName='" + studentName +
                "', department='" + department + "', email='" + email + "', marks=" + marks + "}";
    }
}
