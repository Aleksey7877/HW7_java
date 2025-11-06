package com.example.hellospring.web;

import com.example.hellospring.domain.Message;
import com.example.hellospring.service.MessageService;
import com.example.hellospring.web.dto.CreateMessageRequest;
import com.example.hellospring.web.dto.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
public class MessageController {

    private final MessageService service;

    public MessageController(MessageService service) {
        this.service = service;
    }


    @GetMapping("/nplus1")
    public List<MessageResponse> getNPlus1() {
        return service.getLatestMessagesNPlus1();
    }

    @GetMapping("/optimized")
    public List<MessageResponse> getOptimized() {
        return service.getLatestMessagesOptimized();
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse create(@RequestBody CreateMessageRequest request) {
        return service.create(request.content(), request.username());
    }


    @GetMapping("/fail/{id}")
    public ResponseEntity<?> fail(@PathVariable Long id) {
        try {
            Message message = service.getMessageToFail(id);

            return ResponseEntity.ok(message);
        } catch (Exception e) {
            String msg = "Ожидаемая ошибка LazyInitializationException (Proxy), " +
                    "так как author = LAZY и метод сервиса без @Transactional. " +
                    "Решения: добавить @Transactional или возвращать DTO с заранее загруженными данными.";
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(msg);
        }
    }
}
