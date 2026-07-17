# Deployment Guide - Multiple Approaches

## Table of Contents

1. [Local Development](#local-development)
2. [Docker Compose](#docker-compose)
3. [Kubernetes](#kubernetes)
4. [AWS ECS](#aws-ecs)
5. [AWS EKS](#aws-eks)
6. [Azure AKS](#azure-aks)
7. [GCP GKE](#gcp-gke)
8. [Production Checklist](#production-checklist)

---

## Local Development

### Prerequisites

```bash
# Required software
java -version          # Java 21
mvn -version           # Maven 3.9+
docker --version       # Docker Desktop
docker-compose --version
git --version
```

### Setup Steps

```bash
# 1. Clone repository
git clone https://github.com/yourusername/digital-banking-platform.git
cd digital-banking-platform

# 2. Start infrastructure only
docker-compose up -d zookeeper kafka axon-server postgres-eventstore postgres-query redis

# 3. Wait for infrastructure
sleep 30

# 4. Build project
mvn clean install -DskipTests

# 5. Start services (each in separate terminal)
cd service-discovery && mvn spring-boot:run
cd config-server && mvn spring-boot:run
cd gateway-service && mvn spring-boot:run
cd account-service && mvn spring-boot:run
cd payment-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
cd fraud-detection-service && mvn spring-boot:run
cd audit-service && mvn spring-boot:run
```

### Verify Installation

```bash
# Check services
curl http://localhost:8761    # Eureka
curl http://localhost:8080    # Gateway
curl http://localhost:8081/actuator/health
curl http://localhost:9090    # Prometheus
curl http://localhost:3000    # Grafana (admin/admin)
```

---

## Docker Compose

### Full Stack Deployment

```bash
# Build and start everything
docker-compose up -d --build

# View logs
docker-compose logs -f [service-name]

# Scale a service
docker-compose up -d --scale payment-service=3

# Stop everything
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

### Individual Service Deployment

```bash
# Build single service
docker-compose build account-service

# Start single service
docker-compose up -d account-service

# View service logs
docker-compose logs -f account-service
```

### Production Docker Compose

```yaml
# docker-compose.prod.yml
version: '3.8'

services:
  gateway-service:
    build:
      context: ./gateway-service
      dockerfile: Dockerfile
      target: production
    deploy:
      replicas: 3
      resources:
        limits:
          cpus: '1.0'
          memory: 512M
        reservations:
          cpus: '0.5'
          memory: 256M
      restart_policy:
        condition: on-failure
        delay: 5s
        max_attempts: 3
    environment:
      - SPRING_PROFILES_ACTIVE=production
      - JAVA_OPTS=-Xmx256m -Xms256m
```

```bash
# Deploy production stack
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

---

## Kubernetes

### Prerequisites

```bash
# Install tools
kubectl version --client
minikube version       # For local
# or
kind version           # For local
```

### Local Kubernetes (Minikube)

```bash
# Start minikube
minikube start --memory=4096 --cpus=2

# Enable ingress addon
minikube addons enable ingress

# Build images locally
eval $(minikube docker-env)
docker-compose build

# Apply configurations
kubectl apply -f kubernetes/namespace.yml
kubectl apply -f kubernetes/configmaps/
kubectl apply -f kubernetes/deployments/

# Check status
kubectl get pods -n banking
kubectl get svc -n banking

# Access services
minikube service gateway-service-external -n banking
```

### Production Kubernetes

```bash
# 1. Create namespace
kubectl apply -f kubernetes/namespace.yml

# 2. Create secrets
kubectl create secret generic banking-secrets \
  --from-literal=db-password=your-secure-password \
  --from-literal=jwt-secret=your-jwt-secret \
  -n banking

# 3. Apply ConfigMaps
kubectl apply -f kubernetes/configmaps/

# 4. Deploy infrastructure
kubectl apply -f kubernetes/deployments/kafka.yml
kubectl apply -f kubernetes/deployments/postgres.yml
kubectl apply -f kubernetes/deployments/redis.yml
kubectl apply -f kubernetes/deployments/axon-server.yml

# 5. Wait for infrastructure
kubectl wait --for=condition=ready pod -l app=kafka -n banking --timeout=300s

# 6. Deploy application services
kubectl apply -f kubernetes/deployments/service-discovery.yml
kubectl apply -f kubernetes/deployments/gateway-service.yml
kubectl apply -f kubernetes/deployments/account-service.yml
kubectl apply -f kubernetes/deployments/payment-service.yml
kubectl apply -f kubernetes/deployments/notification-service.yml
kubectl apply -f kubernetes/deployments/fraud-detection-service.yml
kubectl apply -f kubernetes/deployments/audit-service.yml

# 7. Deploy monitoring
kubectl apply -f kubernetes/deployments/prometheus.yml
kubectl apply -f kubernetes/deployments/grafana.yml
kubectl apply -f kubernetes/deployments/zipkin.yml

# 8. Verify
kubectl get pods -n banking
kubectl logs -f deployment/gateway-service -n banking
```

### Helm Chart (Optional)

```yaml
# helm/banking-platform/values.yaml
replicaCount:
  gateway: 3
  account: 3
  payment: 3
  notification: 2
  fraudDetection: 2
  audit: 2

resources:
  gateway:
    requests:
      memory: "256Mi"
      cpu: "250m"
    limits:
      memory: "512Mi"
      cpu: "500m"

autoscaling:
  enabled: true
  minReplicas: 2
  maxReplicas: 10
  targetCPUUtilizationPercentage: 70
```

```bash
# Install with Helm
helm install banking ./helm/banking-platform \
  --namespace banking \
  --create-namespace

# Upgrade
helm upgrade banking ./helm/banking-platform -n banking

# Uninstall
helm uninstall banking -n banking
```

---

## AWS ECS

### Prerequisites

```bash
# Install AWS CLI
aws configure

# Install ECS CLI
sudo curl -Lo /usr/local/bin/ecs-cli https://amazon-ecs-cli.s3.amazonaws.com/ecs-cli-linux-amd64-latest
sudo chmod +x /usr/local/bin/ecs-cli
```

### Setup

```bash
# Configure ECS CLI
ecs-cli configure --cluster banking-cluster \
  --default-launch-type FARGATE \
  --region us-east-1

# Create ECR repositories
aws ecr create-repository --repository-name gateway-service
aws ecr create-repository --repository-name account-service
aws ecr create-repository --repository-name payment-service
aws ecr create-repository --repository-name notification-service
aws ecr create-repository --repository-name fraud-detection-service
aws ecr create-repository --repository-name audit-service

# Login to ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-east-1.amazonaws.com
```

### Build and Push

```bash
# Build images
docker-compose build

# Tag images
docker tag digitalbanking/gateway-service:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/gateway-service:latest
docker tag digitalbanking/account-service:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/account-service:latest
# ... repeat for all services

# Push images
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/gateway-service:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/account-service:latest
# ... repeat for all services
```

### Deploy

```bash
# Create ECS cluster
ecs-cli up --cluster-name banking-cluster --launch-type FARGATE

# Deploy services
ecs-cli compose --project-name banking up

# Check status
ecs-cli ps

# View logs
ecs-cli logs banking-gateway-service --follow
```

### CloudFormation Template

```yaml
# cloudformation/ecs-cluster.yml
AWSTemplateFormatVersion: '2010-09-09'
Description: 'Banking Platform ECS Cluster'

Resources:
  ECSCluster:
    Type: AWS::ECS::Cluster
    Properties:
      ClusterName: banking-cluster

  GatewayService:
    Type: AWS::ECS::Service
    DependsOn: ALBListener
    Properties:
      Cluster: !Ref ECSCluster
      DesiredCount: 2
      LaunchType: FARGATE
      TaskDefinition: !Ref GatewayTaskDefinition
      LoadBalancers:
        - ContainerName: gateway-service
          ContainerPort: 8080
          TargetGroupArn: !Ref GatewayTargetGroup
```

---

## AWS EKS

### Setup

```bash
# Create EKS cluster
eksctl create cluster \
  --name banking-cluster \
  --region us-east-1 \
  --nodegroup-name banking-nodes \
  --node-type t3.medium \
  --nodes 3

# Update kubeconfig
aws eks update-kubeconfig --name banking-cluster --region us-east-1

# Verify
kubectl get nodes
```

### Deploy

```bash
# Apply all configurations
kubectl apply -f kubernetes/

# Check status
kubectl get pods -n banking
kubectl get svc -n banking
```

### ALB Ingress

```yaml
# kubernetes/ingress.yml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: banking-ingress
  namespace: banking
  annotations:
    kubernetes.io/ingress.class: alb
    alb.ingress.kubernetes.io/scheme: internet-facing
    alb.ingress.kubernetes.io/target-type: ip
spec:
  rules:
    - host: api.yourdomain.com
      http:
        paths:
          - path: /
            pathType: Prefix
            backend:
              service:
                name: gateway-service
                port:
                  number: 8080
```

---

## Azure AKS

### Setup

```bash
# Create AKS cluster
az aks create \
  --resource-group banking-rg \
  --name banking-cluster \
  --node-count 3 \
  --node-vm-size Standard_DS2_v2 \
  --enable-addons monitoring

# Get credentials
az aks get-credentials --resource-group banking-rg --name banking-cluster

# Verify
kubectl get nodes
```

### Deploy

```bash
# Apply configurations
kubectl apply -f kubernetes/

# Check status
kubectl get pods -n banking
```

---

## GCP GKE

### Setup

```bash
# Create GKE cluster
gcloud container clusters create banking-cluster \
  --num-nodes=3 \
  --machine-type=e2-medium \
  --zone=us-central1-a

# Get credentials
gcloud container clusters get-credentials banking-cluster --zone us-central1-a

# Verify
kubectl get nodes
```

### Deploy

```bash
# Apply configurations
kubectl apply -f kubernetes/

# Check status
kubectl get pods -n banking
```

---

## Production Checklist

### Security

- [ ] Enable HTTPS everywhere
- [ ] Use secrets management (AWS Secrets Manager, Azure Key Vault, etc.)
- [ ] Implement RBAC
- [ ] Enable audit logging
- [ ] Configure network policies
- [ ] Scan images for vulnerabilities
- [ ] Enable encryption at rest and in transit

### Reliability

- [ ] Configure health checks
- [ ] Set up auto-scaling
- [ ] Configure resource limits
- [ ] Implement circuit breakers
- [ ] Set up retry policies
- [ ] Configure dead letter queues
- [ ] Test failover scenarios

### Monitoring

- [ ] Deploy Prometheus + Grafana
- [ ] Set up distributed tracing (Zipkin)
- [ ] Configure log aggregation (ELK)
- [ ] Create dashboards for key metrics
- [ ] Set up alerts for critical issues
- [ ] Monitor business metrics

### Performance

- [ ] Load test all services
- [ ] Optimize database queries
- [ ] Configure caching (Redis)
- [ ] Enable connection pooling
- [ ] Set up CDN for static assets
- [ ] Optimize container images

### Operations

- [ ] Create runbooks for common issues
- [ ] Set up CI/CD pipeline
- [ ] Configure backup and restore
- [ ] Document disaster recovery procedures
- [ ] Set up on-call rotation
- [ ] Create capacity planning model

---

## CI/CD Pipeline

### GitHub Actions

```yaml
# .github/workflows/deploy.yml
name: Deploy to Production

on:
  push:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 21
        uses: actions/setup-java@v3
        with:
          java-version: '21'
          distribution: 'temurin'
          
      - name: Build with Maven
        run: mvn clean package -DskipTests
        
      - name: Run Tests
        run: mvn test
        
      - name: Build Docker images
        run: docker-compose build
        
      - name: Push to ECR
        run: |
          aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin ${{ secrets.AWS_ACCOUNT_ID }}.dkr.ecr.us-east-1.amazonaws.com
          docker-compose push
          
  deploy:
    needs: build
    runs-on: ubuntu-latest
    steps:
      - name: Deploy to ECS
        run: |
          aws ecs update-service --cluster banking-cluster --service gateway-service --force-new-deployment
          aws ecs update-service --cluster banking-cluster --service account-service --force-new-deployment
          # ... repeat for all services
```

---

## Troubleshooting

### Common Issues

```bash
# Service won't start
kubectl logs deployment/account-service -n banking --previous

# Pod stuck in pending
kubectl describe pod <pod-name> -n banking

# Service unreachable
kubectl get endpoints -n banking

# Kafka connection issues
kubectl exec -it kafka-0 -n banking -- kafka-topics --bootstrap-server localhost:9092 --list

# Database connection issues
kubectl exec -it postgres-query-0 -n banking -- psql -U admin -d banking_query -c "\dt"
```

### Debug Commands

```bash
# Check pod resources
kubectl top pods -n banking

# Check node resources
kubectl top nodes

# View service logs
kubectl logs -f deployment/gateway-service -n banking --all-containers

# Execute into pod
kubectl exec -it <pod-name> -n banking -- /bin/sh

# Port forward for local access
kubectl port-forward svc/gateway-service 8080:8080 -n banking
```
