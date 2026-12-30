# Direct Service Access vs Spring Cloud Gateway

| Aspect | Direct Access (`:8081`, `:8082`, `:8083`) | API Gateway (`:8080`) |
|--------|------------------------------------------|------------------------|
| Single Entry Point | Client must know every host & port | Single URL `http://localhost:8080/api/**` |
| Discovery Routing | Hardcoded URLs | Dynamic `lb://SERVICE-NAME` via Eureka |
| Security / CORS | Duplicated in every service | Centralized in Gateway filters |
| Load Balancing | Client-managed | Automatic via Spring Cloud LoadBalancer |
| Route Examples | `http://localhost:8081/students` | `http://localhost:8080/api/students` |
