# Exercise 2: Spring Boot Exception Explanation & Debugging Steps

## Case: `LazyInitializationException: could not initialize proxy - no Session`
- **Root Cause**: Accessed a `@OneToMany` or `@ManyToOne(fetch = LAZY)` collection outside an active Hibernate transaction (e.g., inside a controller during Jackson JSON serialization).
- **Debugging Steps**:
  1. Check stack trace for entity proxy getter invoked inside `MappingJackson2HttpMessageConverter`.
  2. Inspect entity mapping (`FetchType.LAZY`).
  3. Fix by returning a **DTO** instead of raw entity, using `@EntityGraph` / `JOIN FETCH` in JPQL, or marking the service read method `@Transactional(readOnly = true)`.
