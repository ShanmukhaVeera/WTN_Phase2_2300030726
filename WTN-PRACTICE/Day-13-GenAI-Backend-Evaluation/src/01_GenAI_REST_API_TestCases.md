# Exercise 1: GenAI-Generated REST API Test Cases

| TC ID | Endpoint | Method | Payload / Param | Expected Status | Verification |
|-------|----------|--------|-----------------|-----------------|--------------|
| TC-01 | `/students` | GET | — | 200 OK | Returns JSON array of students |
| TC-02 | `/students/101` | GET | `id=101` | 200 OK | Returns Aarav Sharma |
| TC-03 | `/students/999` | GET | `id=999` | 404 Not Found | `STUDENT_NOT_FOUND` payload |
| TC-04 | `/students` | POST | Valid student JSON | 201 Created | Auto-assigned `studentID` |
| TC-05 | `/students` | POST | Blank name, bad email, marks=150 | 400 Bad Request | Field-level validation errors |
| TC-06 | `/students` | POST | Duplicate email | 409 Conflict | `DUPLICATE_STUDENT` payload |
| TC-07 | `/students/101` | PUT | Updated marks=94 | 200 OK | Persisted update |
| TC-08 | `/students/101` | DELETE | `id=101` | 204 No Content | Subsequent GET returns 404 |
