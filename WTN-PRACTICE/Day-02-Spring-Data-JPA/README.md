# Day 02 – Spring Data JPA and Database Connectivity

## Exercises Covered
- **Exercise 1**: Connected Spring Boot with MySQL `studentdb` (`sql/studentdb.sql`, `application.properties`, `Student` Entity, `StudentRepository extends JpaRepository`), implementing `save()`, `findAll()`, `findById()`, `deleteById()`.
- **Exercise 2**: Custom repository methods: `findByDepartment()`, `findByStudentName()`, `findByMarksGreaterThan()`.
- **Exercise 3**: SQL verification queries included in `sql/studentdb.sql`.

## How to Run
1. Execute `sql/studentdb.sql` in MySQL 8.0.
2. Update credentials in `src/main/resources/application.properties`.
3. Run `mvn spring-boot:run`.

## Output Screenshot
![Day 02 Output](screenshots/output.png)
