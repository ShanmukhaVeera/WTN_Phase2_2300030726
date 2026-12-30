# Day 12 – Event-Driven Microservices using Apache Kafka

Workflow:
`Student Registration → Kafka Producer → student-events topic → Kafka Consumer → Marks Service`

## Files
- `docker-compose.yml` & `kafka-setup-commands.sh` (Zookeeper + Kafka + `student-events` topic)
- `student-producer/` (REST endpoint publishing `StudentRegistrationEvent`)
- `marks-consumer/` (`@KafkaListener` consuming events and initializing marks sheet)

## Output Screenshot
![Day 12 Output](screenshots/output.png)
