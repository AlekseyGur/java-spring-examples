kubectl create namespace my-microservice
eval $(minikube docker-env) && \
./mvnw clean && \
./mvnw install -f ./services/services-interaction-api/pom.xml && \
./mvnw package && \
helm dependency update helm/umbrella/. -n my-microservice && \
# helm dependency build helm/umbrella/. -n my-microservice && \
helm lint helm/umbrella/. -n my-microservice && \
docker build -t first-service:latest ./services/first-service && \
docker build -t second-service:latest ./services/second-service && \
helm upgrade my-release helm/umbrella/. -n my-microservice && \
kubectl delete pod -l app=first-service -n my-microservice --wait=false && \
kubectl delete pod -l app=second-service -n my-microservice --wait=false && \
kubectl delete pod -l app=grafna -n my-microservice --wait=false && \
kubectl delete pod -l app=prmetheus-server -n my-microservice --wait=false
