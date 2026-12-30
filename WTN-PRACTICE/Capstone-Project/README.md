# Capstone Project – End-to-End Full-Stack Student Management Application

Complete structure per Wipro TalentNext guidelines:
- `frontend/` – React dashboard with Login, Registration, Courses, Marks & JWT session storage
- `student-service/` – Spring Security + JWT + RBAC + Resilience4J + Kafka Producer
- `course-service/` – Course Management microservice
- `marks-service/` – Marks Management microservice + Kafka Consumer notifications
- `api-gateway/` – Spring Cloud Gateway routing `/api/students/**`, `/api/courses/**`, `/api/marks/**`
- `eureka-server/` – Netflix Eureka Service Discovery (`:8761`)
- `database/` – MySQL `schema.sql` & `seed.sql`
- `documentation/` – Architecture diagram, RBAC matrix, and Postman collection

## Output Screenshot
![Capstone Output](screenshots/output.png)
