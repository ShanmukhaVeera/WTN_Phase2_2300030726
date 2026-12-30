# Day 11 – Circuit Breaker using Resilience4J

## Exercises Covered
- **Exercise 1–2**: Configured `courseServiceCB` (`slidingWindowSize=5`, `failureRateThreshold=50%`, `waitDurationInOpenState=10s`, fallback method).
- **Exercise 3–5**: Simulates Course Service outage, verifies fallback JSON response, and tracks state transitions: **CLOSED → OPEN → HALF_OPEN → CLOSED**.

## Output Screenshot
![Day 11 Output](screenshots/output.png)
