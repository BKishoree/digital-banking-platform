#!/bin/bash
# Docker Deployment Script for Digital Banking Platform

set -e

echo "=========================================="
echo "  Digital Banking Platform - Docker Deploy"
echo "=========================================="

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "Error: Docker is not installed"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "Error: Docker Compose is not installed"
    exit 1
fi

# Build all services
echo ""
echo "Building all services..."
docker-compose build

# Start infrastructure services first
echo ""
echo "Starting infrastructure services..."
docker-compose up -d zookeeper kafka axon-server postgres-eventstore postgres-query redis

# Wait for infrastructure to be ready
echo ""
echo "Waiting for infrastructure services to be ready..."
sleep 30

# Start monitoring services
echo ""
echo "Starting monitoring services..."
docker-compose up -d elasticsearch prometheus grafana zipkin kibana logstash

# Wait for monitoring to be ready
echo ""
echo "Waiting for monitoring services..."
sleep 20

# Start application services
echo ""
echo "Starting application services..."
docker-compose up -d service-discovery config-server

# Wait for service discovery
echo ""
echo "Waiting for service discovery..."
sleep 15

# Start remaining services
docker-compose up -d gateway-service account-service payment-service notification-service fraud-detection-service audit-service

echo ""
echo "=========================================="
echo "  Deployment Complete!"
echo "=========================================="
echo ""
echo "Service URLs:"
echo "  - Eureka Dashboard:    http://localhost:8761"
echo "  - API Gateway:         http://localhost:8080"
echo "  - GraphQL Playground:  http://localhost:8081/graphql"
echo "  - Prometheus:          http://localhost:9090"
echo "  - Grafana:             http://localhost:3000 (admin/admin)"
echo "  - Zipkin:              http://localhost:9411"
echo "  - Kibana:              http://localhost:5601"
echo "  - Axon Server:         http://localhost:8024"
echo ""
echo "To view logs: docker-compose logs -f [service-name]"
echo "To stop all:  docker-compose down"
