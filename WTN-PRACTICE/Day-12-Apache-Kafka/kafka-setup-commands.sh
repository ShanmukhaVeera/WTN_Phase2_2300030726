#!/bin/bash
# Exercise 1: Start Kafka broker
docker compose up -d

# Exercise 2: Create topic named student-events
docker exec -it $(docker ps -qf "ancestor=confluentinc/cp-kafka:7.6.0") \
  kafka-topics --create --topic student-events --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1

# Verify topic
docker exec -it $(docker ps -qf "ancestor=confluentinc/cp-kafka:7.6.0") \
  kafka-topics --describe --topic student-events --bootstrap-server localhost:9092
