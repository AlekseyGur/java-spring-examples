package ru.alexgur.secondapp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import ru.alexgur.interactionapi.api.SecondServiceClient;
import ru.alexgur.interactionapi.dto.ResponceDto;

import java.util.UUID;

@Slf4j
@RestController
public class Controller implements SecondServiceClient {

    String uniqueInstanceID;

    @Autowired
    private Tracer tracer;

    public Controller() {
        this.uniqueInstanceID = UUID.randomUUID().toString();
    }

    @GetMapping("/")
    public ResponceDto getEcho() {
        return new ResponceDto("first-server", uniqueInstanceID, 200);
    }

    @Override
    public ResponceDto getHello() {

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();

        Span currentSpan = tracer.currentSpan();
        String traceId = currentSpan.context().traceId();
        String spanId = currentSpan.context().spanId();
        String parentId = currentSpan.context().parentId();

        log.info("traceId: {} spanId: {} parentId: {}", traceId, spanId, parentId);

        // B3 - это родной формат Zipkin (Устарел)
        // String traceIdB3 = request.getHeader("X-B3-TraceId");
        // log.info("Received X-B3-TraceId header: {}", traceId);

        String res = "Hello from second server! Server ID: " + uniqueInstanceID;
        return new ResponceDto("second-server",
                res,
                200);
    }

    @Override
    public ResponceDto checkDelay(float delaySeconds)  {
        try {
            Thread.sleep((long) (delaySeconds * 1000.0)); // Задержка в 60 секунд
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return new ResponceDto("second-server",
                "Hello",
                200);
    }

}