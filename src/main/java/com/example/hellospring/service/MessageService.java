package com.example.hellospring.service;

import com.example.hellospring.domain.Message;
import com.example.hellospring.domain.User;
import com.example.hellospring.repository.MessageRepository;
import com.example.hellospring.repository.UserRepository;
import com.example.hellospring.web.dto.MessageResponse;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messages;
    private final UserRepository users;

    public MessageService(MessageRepository messages, UserRepository users) {
        this.messages = messages;
        this.users = users;


        if (messages.count() == 0) {
            User alice = getOrCreateUser("Alice");
            User bob = getOrCreateUser("Bob");

            messages.save(new Message("Hello, JPA and Hibernate!", alice));
            messages.save(new Message("This uses Spring Data JPA interface.", bob));
            messages.save(new Message("Relationships are now managed by ORM.", alice));
        }
    }

    @Transactional
    public MessageResponse create(String content, String username) {
        User author = getOrCreateUser(
                (username == null || username.isBlank()) ? "Anonymous" : username.trim()
        );
        Message message = new Message(content, author);
        Message saved = messages.save(message);
        return toDto(saved);
    }

    @Transactional
    public List<MessageResponse> getLatestMessagesNPlus1() {
        System.out.println("--- N+1 demo ---");
        List<Message> list = messages.findTop30ByOrderByCreatedAtDesc();


        return list.stream()
                .map(m -> {
                    String authorName = m.getAuthor().getUsername(); 
                    return new MessageResponse(m.getId(), m.getContent(), authorName, m.getCreatedAt());
                })
                .toList();
    }

    @Transactional
    public List<MessageResponse> getLatestMessagesOptimized() {
        System.out.println("--- Optimized demo (EntityGraph) ---");

        List<Message> list = messages.findTop30ByOrderByCreatedAtDesc();

        return list.stream()
                .map(this::toDto)
                .toList();
    }


    public Message getMessageToFail(Long id) {
        return messages.findById(id).orElseThrow();
    }

    private User getOrCreateUser(String username) {
        return users.findByUsername(username)
                .orElseGet(() -> users.save(new User(username)));
    }

    private MessageResponse toDto(Message m) {
        return new MessageResponse(
                m.getId(),
                m.getContent(),
                m.getAuthor().getUsername(),
                m.getCreatedAt()
        );
    }
}
