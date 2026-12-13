#!/bin/bash
# Deploy contest-platform locally with Docker Compose
set -e

echo "==> Starting infra (Nacos/RocketMQ/Redis/MySQL/ES)..."
cd infra/docker
docker compose up -d nacos rmq-namesrv rmq-broker-a redis-7001 redis-7002 mysql-master es01
sleep 30

echo "==> Waiting for services..."
for item in nacos:8848 rmq-namesrv:9876 mysql-master:3306 redis-7001:7001 es01:9200; do
  host=$(echo $item | cut -d: -f1)
  port=$(echo $item | cut -d: -f2)
  until nc -z $host $port 2>/dev/null; do
    echo "  Waiting $item..."
    sleep 3
  done
done

echo "==> Seata undo_log init..."
mysql -h 127.0.0.1 -u root -proot < db/schema-init.sql

echo "==> Building all modules..."
cd ../../..
mvn clean package -DskipTests -B

echo "==> Starting 12 services..."
for svc in gateway auth user contest team project submission judge leaderboard search notification ops; do
  nohup java -jar apps/$svc/target/$svc-1.0.0-SNAPSHOT.jar \
    --spring.profiles.active=dev \
    > /tmp/$svc.log 2>&1 &
  echo "  Started $svc (PID $!)"
done

echo "==> Deploy complete. Gateway: http://localhost:8080"
