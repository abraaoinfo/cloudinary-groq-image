#!/bin/bash
/opt/bitnami/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:9092 \
  --create --if-not-exists \
  --topic images.uploaded \
  --partitions 1 \
  --replication-factor 1
