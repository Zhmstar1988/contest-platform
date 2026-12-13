#!/bin/bash
# Apply contest-platform to K8s
set -e
ENV=${1:-dev}

echo "==> Installing Istio..."
istioctl install --set profile=minimal --set components.cni.enabled=true -y || true

echo "==> Creating namespace..."
kubectl apply -f deploy/istio/namespace-labels.yaml

echo "==> Helm install..."
helm upgrade --install contest-platform deploy/helm/contest-platform \
  -f deploy/helm/contest-platform/values.yaml \
  -f deploy/helm/contest-platform/values/values-${ENV}.yaml \
  --namespace contest-${ENV} --create-namespace --wait

echo "==> Verifying..."
kubectl get pods -n contest-${ENV}
echo "Done."
