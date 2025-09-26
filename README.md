# k8s-helm-kafka-log4j2-logstash-elasticsearch-kibana

Заготовка для k8s-helm-kafka-log4j2-logstash-elasticsearch-kibana

Архитектура системы логирования на базе Kubernetes

- Kafka — распределённый брокер сообщений для буферизации и надёжной передачи логов между компонентами системы
- Helm — менеджер пакетов Kubernetes для удобного развёртывания и управления конфигурациями
- Log4j2 — библиотека логирования Java-приложений, отправляющая данные в Kafka
- Logstash — инструмент для сбора, обработки и нормализации логов перед сохранением
- Elasticsearch — поисковый движок для хранения, индексации и быстрого поиска логов
- Kibana — веб-интерфейс для визуализации, анализа и мониторинга логов в Elasticsearch

В проекте first-service записывает данные в kafka, в топик all_msg_types. Из этого топика logstash получает данные и отправляет в топики error и warning, сортируя в процессе чтения. Затем сервис second-service считывает данные и выводит себе в консоль.

Из-за проблем с блокировками есть сложности с настройкой Kibana и elasticsearch. Поэтому их стоит закомментировать из кода при запуске.

В файле refresh_pods.sh скрипты для пересборки сервисов и конфигов.

Ещё некоторые полезные команды в этом проекте:

```Bash
# Удалить данные кафки 
helm uninstall my-release -n my-microservice
kubectl delete pvc -l app.kubernetes.io/instance=my-release -n my-microservice

# Узнать из-за чего упала пода (поле LastState может иметь значение OOMKilled):
kubectl describe pod/my-release-kafka-controller-0  -n my-microservice

# Переход в консоль сервера
kubectl exec -it my-release-kafka-controller-0 -n my-microservice -- bash

# Проверка очереди источника ошибок (должны быть всё: INFO, WARN, ERROR):
kubectl exec -it my-release-kafka-controller-0 -n my-microservice -- bash
kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic all_msg_types

# Проверка очереди WARN:
kubectl exec -it my-release-kafka-controller-0 -n my-microservice -- bash
kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic error

# Проверка очереди ERROR:
kubectl exec -it my-release-kafka-controller-0 -n my-microservice -- bash
kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic warning

# Отправка тестового сообщения:
echo "Test" | kafka-console-producer.sh --bootstrap-server localhost:9092 --topic all_msg_types

# Создание топика:
kafka-topics.sh \
  --create \
  --bootstrap-server localhost:9092 \
  --topic all_msg_types \
  --partitions 3 \
  --replication-factor 1

# Для проверки переменных окружения конфигмап и секретов заходим в любой под и делаем:
TOKEN=$(cat /var/run/secrets/kubernetes.io/serviceaccount/token)

curl -k -H "Authorization: Bearer $TOKEN" https://kubernetes.default.svc/api/v1/namespaces/my-microservice/configmaps/microservice-cfg

curl -k -H "Authorization: Bearer $TOKEN"
  https://kubernetes.default.svc/api/v1/namespaces/my-microservice/secrets/db-secrets
```