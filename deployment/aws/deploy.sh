#!/bin/bash
# AWS ECS Deployment Script for Digital Banking Platform

set -e

echo "=========================================="
echo "  Digital Banking Platform - AWS ECS Deploy"
echo "=========================================="

# Configuration
AWS_REGION="us-east-1"
CLUSTER_NAME="banking-cluster"
ECR_REGISTRY="your-account-id.dkr.ecr.$AWS_REGION.amazonaws.com"
SERVICE_NAME="banking-platform"

# Check if AWS CLI is installed
if ! command -v aws &> /dev/null; then
    echo "Error: AWS CLI is not installed"
    exit 1
fi

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "Error: Docker is not installed"
    exit 1
fi

# Login to ECR
echo ""
echo "Logging in to Amazon ECR..."
aws ecr get-login-password --region $AWS_REGION | docker login --username AWS --password-stdin $ECR_REGISTRY

# Create ECR repositories if they don't exist
echo ""
echo "Creating ECR repositories..."
for service in gateway-service account-service payment-service notification-service fraud-detection-service audit-service; do
    aws ecr describe-repositories --repository-names $service --region $AWS_REGION 2>/dev/null || \
    aws ecr create-repository --repository-name $service --region $AWS_REGION
done

# Build and push images
echo ""
echo "Building and pushing Docker images..."
for service in gateway-service account-service payment-service notification-service fraud-detection-service audit-service; do
    echo "Building $service..."
    docker build -t $ECR_REGISTRY/$service:latest ./$service
    docker push $ECR_REGISTRY/$service:latest
done

# Create ECS cluster if it doesn't exist
echo ""
echo "Creating ECS cluster..."
aws ecs describe-clusters --clusters $CLUSTER_NAME --region $AWS_REGION 2>/dev/null || \
aws ecs create-cluster --cluster-name $CLUSTER_NAME --region $AWS_REGION

# Register task definitions
echo ""
echo "Registering task definitions..."
for service in gateway-service account-service payment-service notification-service fraud-detection-service audit-service; do
    echo "Registering $service task definition..."
    aws ecs register-task-definition \
        --cli-input-json file://./deployment/aws/task-definitions/$service.json \
        --region $AWS_REGION
done

# Create or update services
echo ""
echo "Creating/updating ECS services..."
for service in gateway-service account-service payment-service notification-service fraud-detection-service audit-service; do
    echo "Deploying $service..."
    aws ecs update-service \
        --cluster $CLUSTER_NAME \
        --service $service \
        --task-definition $service:latest \
        --force-new-deployment \
        --region $AWS_REGION 2>/dev/null || \
    aws ecs create-service \
        --cluster $CLUSTER_NAME \
        --service-name $service \
        --task-definition $service:latest \
        --desired-count 2 \
        --launch-type FARGATE \
        --network-configuration "awsvpcConfiguration={subnets=[subnet-xxxxx],securityGroups=[sg-xxxxx],assignPublicIp=ENABLED}" \
        --region $AWS_REGION
done

echo ""
echo "=========================================="
echo "  Deployment Complete!"
echo "=========================================="
echo ""
echo "Cluster: $CLUSTER_NAME"
echo "Region: $AWS_REGION"
echo ""
echo "To check service status:"
echo "  aws ecs describe-services --cluster $CLUSTER_NAME --services $SERVICE_NAME --region $AWS_REGION"
echo ""
echo "To view logs:"
echo "  aws logs tail /ecs/$SERVICE_NAME --follow --region $AWS_REGION"
