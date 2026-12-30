# Exercise 4: GenAI Service Class Review & Improvements

| Area | Original Issue | Recommended Improvement |
|------|----------------|-------------------------|
| Transactions | Missing `@Transactional` | Add `@Transactional(readOnly = true)` for reads, `@Transactional` for writes |
| Error Handling | Generic `RuntimeException` | Use typed domain exceptions (`StudentNotFoundException`) + `@RestControllerAdvice` |
| API Contract | Exposes JPA entity directly | Map through immutable Java `record` DTOs |
| Validation | Manual `if` checks | Use Jakarta Bean Validation (`@Valid`, `@Email`, `@Min`, `@Max`) |
| Observability | `System.out.println()` | Use SLF4J structured logging (`LoggerFactory.getLogger`) |
