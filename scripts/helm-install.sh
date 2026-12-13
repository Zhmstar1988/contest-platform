#!/bin/bash
# Helm install/upgrade contest-platform
set -e
ENV=${1:-dev}
ACTION=${2:-upgrade}

echo "==> Helm ${ACTION} contest-platform (${ENV})..."
helm ${ACTION} contest-platform deploy/helm/contest-platform \
  -f deploy/helm/contest-platform/values.yaml \
  -f deploy/helm/contest-platform/values/values-${ENV}.yaml \
  --namespace contest-${ENV} --create-namespace \
  --wait --timeout 10m

echo "==> Status..."
helm status contest-platform -n contest-${ENV}
kubectl get pods -n contest-${ENV}
