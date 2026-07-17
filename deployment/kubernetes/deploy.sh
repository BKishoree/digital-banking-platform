#!/bin/bash
# Kubernetes Deployment Script for Digital Banking Platform

set -e

echo "=========================================="
echo "  Digital Banking Platform - K8s Deploy"
echo "=========================================="

# Check if kubectl is installed
if ! command -v kubectl &> /dev/null; then
    echo "Error: kubectl is not installed"
    exit 1
fi

# Check if we can connect to cluster
if ! kubectl cluster-info &> /dev/null; then
    echo "Error: Cannot connect to Kubernetes cluster"
    exit 1
fi

# Create namespace
echo ""
echo "Creating namespace..."
kubectl apply -f kubernetes/namespace.yml

# Apply ConfigMaps and Secrets
echo ""
echo "Applying configurations..."
kubectl apply -f kubernetes/configmaps/

# Apply infrastructure services
echo ""
echo "Deploying infrastructure services..."
kubectl apply -f kubernetes/deployments/service-discovery.yml
kubectl apply -f kubernetes/deployments/kafka.yml
kubectl apply -f kubernetes/deployments/postgres.yml
kubectl apply -f kubernetes/deployments/redis.yml
kubectl apply -f kubernetes/deployments/axon-server.yml

# Wait for infrastructure
echo ""
echo "Waiting for infrastructure services..."
kubectl wait --for=condition=ready pod -l app=service-discovery -n banking --timeout=120s
kubectl wait --for=condition=ready pod -l app=kafka -n banking --timeout=120s
kubectl wait --for=condition=ready pod -l app=postgres -n banking --timeout=120s

# Deploy application services
echo ""
echo "Deploying application services..."
kubectl apply -f kubernetes/deployments/gateway-service.yml
kubectl apply -f kubernetes/deployments/account-service.yml
kubectl apply -f kubernetes/deployments/payment-service.yml
kubectl apply -f kubernetes/deployments/notification-service.yml
kubectl apply -f kubernetes/deployments/fraud-detection-service.yml
kubectl apply -f kubernetes/deployments/audit-service.yml

# Deploy monitoring stack
echo ""
echo "Deploying monitoring stack..."
kubectl apply -f kubernetes/deployments/prometheus.yml
kubectl apply -f kubernetes/deployments/grafana.yml
kubectl apply -f kubernetes/deployments/zipkin.yml
kubectl apply -f kubernetes/deployments/elasticsearch.yml

# Wait for all pods
echo ""
echo "Waiting for all pods to be ready..."
kubectl wait --for=condition=ready pod -l app=gateway-service -n banking --timeout=120s
kubectl wait --for=condition=ready pod -l app=account-service -n banking --timeout=120s

echo ""
echo "=========================================="
echo "  Deployment Complete!"
echo "=========================================="
echo ""
echo "To get service URLs:"
echo "  kubectl get svc -n banking"
echo ""
echo "To view pods:"
echo "  kubectl get pods -n banking"
echo ""
echo "To view logs:"
echo "  kubectl logs -f deployment/account-service -n banking"
echo ""
echo "To access Prometheus port-forward:"
echo "  kubectl port-forward svc/prometheus 9090:9090 -n banking"
echo ""
echo "To access Grafana port-forward:"
echo "  kubectl port-forward svc/grafana 3000:3000 -n banking"
