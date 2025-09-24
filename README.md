# k8s-helm-kafka-log4j2-logstash-elasticsearch-kibana

Заготовка для k8s-helm-kafka-log4j2-logstash-elasticsearch-kibana

В файле refresh_pods.sh скрипты для пересборки сервисов и конфигов.



kafka-topics.sh \
  --create \
  --bootstrap-server localhost:9092 \
  --topic all_msg_types \
  --partitions 1 \
  --replication-factor 1

kafka-topics.sh --bootstrap-server localhost:9092 --list

echo "Test" | kafka-console-producer.sh --bootstrap-server localhost:9092 --topic all_msg_types

echo 'Test message' | kafka-console-producer.sh --bootstrap-server localhost:9092 --topic all_msg_types

kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic all_msg_types --from-beginning --timeout-ms 15000
