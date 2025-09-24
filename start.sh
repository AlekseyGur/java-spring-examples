# перед выполнением установить в систему ставим minikube
# https://minikube.sigs.k8s.io/
# командой
# curl -LO https://storage.googleapis.com/minikube/releases/latest/minikube_latest_amd64.deb
# sudo dpkg -i minikube_latest_amd64.deb
# ставим kubectl:
# apt/snap install kubectl --classic
# ставим helm:
# snap install helm --classic


# создаём jar файлы
sh mvnw clean package

# запускаем готовую систему kubernates
minikube start
minikube addons enable ingress
minikube dashboard

# В отдельном терминале прописываем переменные окружения 
# minikube для доступа через docker команду
eval $(minikube docker-env)

kubectl cluster-info # информация о кластере

# создаём образы (внутри minikube!), в которые добавляем jar Файлы для запуска
docker build -t first-service:latest ./services/first-service
docker build -t second-service:latest ./services/second-service

# создать пространство имен
kubectl create namespace my-microservice

# Установка zipkin: https://github.com/openzipkin/zipkin-helm
# helm repo add zipkin https://zipkin.io/zipkin-helm
# helm repo add bitnami https://charts.bitnami.com/bitnami
# helm repo update
# helm install zipkin zipkin/zipkin -n my-microservice

# Проброс порта
kubectl port-forward deployment/zipkin 9411:9411 -n my-microservice
kubectl port-forward svc/grafana 3000:3000 -n my-microservice
kubectl port-forward svc/my-release-prometheus-server 4000:80 -n my-microservice
# kubectl port-forward pod/my-release-zipkin-89ffcbd97-rq899 9411:9411 -n my-microservice

# готовим helm umbrella
helm dependency update helm/umbrella/. -n my-microservice
helm lint helm/umbrella/. -n my-microservice

# вместо my-release можно поставить любое название
helm install my-release helm/umbrella/. -n my-microservice # namespace указывать явно, чтобы zipkin понял!
helm install my-release helm/umbrella/. -n my-microservice --dry-run --debug # режим отладки
# helm upgrade my-release helm/umbrella/. -n my-microservice
# helm upgrade my-release helm/umbrella/. --dry-run --debug -n my-microservice

helm list # Просмотр всех релизов
helm status my-release # проверка статуса
# helm rollback my-release <версия>  # Откат к предыдущей версии
# helm upgrade my-release helm/umbrella/. # Обновление
# helm uninstall my-release -n my-microservice # Удаление
kubectl rollout restart deployments -n my-microservice # переустановка

# останавливаем и удаляем окружение
# minikube stop
# minikube delete



# Для проверки переменных окружения конфигмап и секретов заходим в любой под и делаем:
TOKEN=$(cat /var/run/secrets/kubernetes.io/serviceaccount/token)

curl -k -H "Authorization: Bearer $TOKEN" https://kubernetes.default.svc/api/v1/namespaces/my-microservice/configmaps/microservice-cfg

curl -k -H "Authorization: Bearer $TOKEN"
  https://kubernetes.default.svc/api/v1/namespaces/my-microservice/secrets/db-secrets