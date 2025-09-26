package ru.alexgur.secondapp;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumer {

    @KafkaListener(
        topics = "all_msg_types"
    )
    public void listenAll(ConsumerRecord<String, String> record) throws InterruptedException {

        System.out.println(
                "Получено сообщение из топика all_msg_types =" +
                        record.value() +
                        ", ключ=" +
                        record.key() +
                        ", номер партиции=" +
                        record.partition() +
                        ", офсет=" +
                        record.offset());
    }

    @KafkaListener(topics = "error")
    public void listenError(ConsumerRecord<String, String> record) throws InterruptedException {

        System.out.println(
                "Получено сообщение из топика error =" +
                        record.value() +
                        ", ключ=" +
                        record.key() +
                        ", номер партиции=" +
                        record.partition() +
                        ", офсет=" +
                        record.offset());
    }

    @KafkaListener(topics = "warning")
    public void listenWarn(ConsumerRecord<String, String> record) throws InterruptedException {

        System.out.println(
                "Получено сообщение из топика warning =" +
            record.value() +
            ", ключ=" + 
            record.key() +
            ", номер партиции=" + 
            record.partition() +
            ", офсет=" +
            record.offset()
        );
    }
}
