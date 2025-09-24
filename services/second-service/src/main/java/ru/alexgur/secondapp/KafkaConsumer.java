package ru.alexgur.secondapp;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class KafkaConsumer {

    @KafkaListener(
        topics = "all_msg_types"
    )
    public void listen(ConsumerRecord<String, String> record) throws InterruptedException {

        System.out.println(
            "Получено сообщение: значение=" + 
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
