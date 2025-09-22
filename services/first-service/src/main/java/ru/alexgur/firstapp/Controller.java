package ru.alexgur.firstapp;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.alexgur.interactionapi.api.SecondServiceClient;
import ru.alexgur.interactionapi.dto.RequestDto;
import ru.alexgur.interactionapi.dto.ResponceDto;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class Controller {
    private final SecondServiceClient secondServiceClient;

    // Эти данные загружаются из ConfigMap, который доступен в папке /configs
    @Value("${greeter.message}")
    private String greeterMessage;

    // Эти данные берём из секрета, который записан в переменные окружения
    @Value("${DATABASE_USERNAME}")
    private String dbName;

    @GetMapping("/")
    public ResponceDto getInfo() {
        return new ResponceDto("first-server",
                "Msg from application.yaml: " + greeterMessage + "; db username: " + dbName,
                200);
    }

    @GetMapping("/hello")
    public ResponceDto checkSecondService() {

        ResponceDto hello = secondServiceClient.getHello();
        String res = "First server got msg from second server's instance: " + hello.getText();
        return new ResponceDto("first-server", res, hello.getStatusCode());
    }

    @GetMapping("/test")
    public ResponceDto getTest(RequestDto req) {
        Map<String, String> result = new HashMap<>();

        // Получаем переменные окружения
        result.put("Environment Variables:", "");
        System.getenv().forEach((key, value) -> result.put(key, value));

        return new ResponceDto("first-server",
                req.getText() + result.toString(),
                200);
    }
}
