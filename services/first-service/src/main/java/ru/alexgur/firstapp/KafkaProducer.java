package ru.alexgur.firstapp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class KafkaProducer {
    @Scheduled(fixedRate = 1000) // Запуск каждые 1000 мс (1 секунда)
    public void sendLogMessage() {
        String message = LocalDateTime.now().toString();

        // Это НЕ будет отправляться в Kafka из-за настроек логирования
        // в log4j2.xml и application.* файлах.
        log.info("Success send INFO to Kafka: {}", message);

        // Это будет отправляться в Kafka
        log.warn("Success send WARN to Kafka: {}", message);
        log.error("Success send ERROR to Kafka: {}", message);
    }
}