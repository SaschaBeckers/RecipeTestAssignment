#!/bin/bash
set -euo pipefail
cd ${0%/*}

docker stop recipe-db price-calculator recipe-service &> /dev/null || true
docker rm recipe-db price-calculator recipe-service &> /dev/null || true
docker network create recipe-net &> /dev/null || true

echo 'starting PostgreSQL...'
docker run -d --rm \
  --name recipe-db \
  --network recipe-net \
  -p 5432:5432 \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -v $(pwd)/recipe-service/src/main/resources/scripts:/scripts:ro \
  postgres:17

echo 'waiting for db startup'
until docker exec recipe-db pg_isready -h localhost > /dev/null; do
  sleep 0.5
done

echo 'loading schema and seed data'
docker exec recipe-db psql -U postgres -f /scripts/schema.sql

echo 'starting price-calculator...'
docker run -d --rm \
  --name price-calculator \
  --network recipe-net \
  -p 8082:8080 \
  price-calculator

echo 'starting recipe-service...'
docker run -d --rm \
  --name recipe-service \
  --network recipe-net \
  -p 8080:8080 \
  -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://recipe-db:5432/postgres \
  -e QUARKUS_REST_CLIENT_PRICE_CALCULATOR_URL=http://price-calculator:8080 \
  recipe-service

until [[ "$(curl -s -o /dev/null -w ''%{http_code}'' http://localhost:8080/q/health)" == "200" ]]; do
  sleep 0.5
done
echo 'all containers started'
echo 'recipe-service: http://localhost:8080'
echo 'price-calculator: http://localhost:8082'
