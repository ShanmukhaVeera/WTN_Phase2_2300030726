package com.wtn.kafka.producer;

public record StudentRegistrationEvent(Long studentId, String studentName, String department, String email, String timestamp) {}
