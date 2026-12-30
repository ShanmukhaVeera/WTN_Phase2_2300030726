# WTN Capstone – System Architecture

```mermaid
flowchart LR
    UI["React Frontend (JWT Auth)"] --> GW["API Gateway (:8080)"]
    GW --> EU["Eureka Server (:8761)"]
    GW --> ST["Student Service (:8081)<br/>JWT • RBAC • Resilience4J"]
    GW --> CR["Course Service (:8082)"]
    GW --> MK["Marks Service (:8083)<br/>Kafka Consumer • Notifications"]
    ST -->|Kafka: student-events| KF[("Apache Kafka")]
    KF --> MK
    ST --> DB1[("wtn_student_db")]
    CR --> DB2[("wtn_course_db")]
    MK --> DB3[("wtn_marks_db")]
```

## Security Matrix (RBAC)
- **ADMIN**: Full CRUD across Students, Courses, Marks
- **FACULTY**: Register students, manage courses, enter marks
- **STUDENT**: Read-only access to own profile, enrolled courses, and marks
