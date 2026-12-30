# Monolithic Architecture, Module Dependencies & Comparison

## Exercise 2: Dependencies Between Modules
- `StudentModule` → depends on `DepartmentModule` (validates department code) & `CourseModule` (enrolled course)
- `MarksModule` → depends on `StudentModule` (studentId) & `CourseModule` (courseId)
- Shared database schema (`studentdb`) causes tight coupling — a schema change in `departments` impacts `students` and `marks`.

## Exercise 3: Monolithic Architecture Diagram
```mermaid
flowchart TB
    Client["Client (Web / Postman)"] --> App["Single Spring Boot Monolith (Port 8080)"]
    subgraph App
        S["Student Module"] --> D["Department Module"]
        S --> C["Course Module"]
        M["Marks Module"] --> S
        M --> C
    end
    App --> DB[("Single Shared MySQL DB")]
```

## Exercise 4: Monolithic vs Microservices Comparison
| Feature | Monolithic | Microservices |
|---------|-----------|---------------|
| Deployment | Single JAR/WAR unit | Independent per-service deployment |
| Scaling | Scale entire app | Scale only bottleneck services (e.g., Marks) |
| Fault Isolation | One crash brings down whole app | Isolated failures + Resilience4J fallbacks |
| Database | Shared database | Database-per-service pattern |
| Tech Stack | Single stack | Polyglot possible |
| Complexity | Simple initially | Higher ops complexity (Eureka, Gateway, Kafka) |
