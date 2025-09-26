eval $(minikube docker-env)
kubectl create namespace my-microservice
helm uninstall my-release -n my-microservice
kubectl delete configmap my-release-kibana-helm-scripts -n my-microservice 2>/dev/null 
kubectl delete serviceaccount pre-install-my-release-kibana -n my-microservice 2>/dev/null 
kubectl delete role pre-install-my-release-kibana -n my-microservice 2>/dev/null 
kubectl delete rolebinding pre-install-my-release-kibana -n my-microservice 2>/dev/null 
kubectl delete job pre-install-my-release-kibana -n my-microservice 2>/dev/null 

./mvnw clean package && \
./mvnw package && \
helm dependency update helm/umbrella/. -n my-microservice && \
helm dependency build helm/umbrella/. -n my-microservice && \
helm lint helm/umbrella/. -n my-microservice && \
docker build -t first-service:latest ./services/first-service && \
docker build -t second-service:latest ./services/second-service && \
{
    if [[ $(helm list -n my-microservice --short | grep "my-release" | wc -l) == "0" ]]; then
        echo "Устанавливаем новый релиз my-release..."
        helm install my-release helm/umbrella/. -n my-microservice
    else 
        echo "Обновляем существующий релиз my-release..."
        helm upgrade my-release helm/umbrella/. -n my-microservice && \
        kubectl delete pod -l app=first-service -n my-microservice --wait=false && \
        kubectl delete pod -l app=second-service -n my-microservice --wait=false && \
        kubectl delete pod -l app=grafna -n my-microservice --wait=false && \
        kubectl delete pod -l app=kafka -n my-microservice --wait=false && \
        kubectl delete pod -l app=prmetheus-server -n my-microservice --wait=false
    fi
}