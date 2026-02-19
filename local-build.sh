#!/bin/bash
set -euo pipefail
cd ${0%/*}

echo 'building price-calculator...'
cd price-calculator
mvn clean package -DskipTests
docker build -t price-calculator .

echo 'building recipe-service...'
cd ../recipe-service
mvn clean package -DskipTests
docker build -t recipe-service .

echo 'build complete'
