package com.example.covoiturage.Service;

import com.example.covoiturage.Model.ChatMessage;
import com.example.covoiturage.Repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// service/ChatService.java
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository repo;

    public ChatMessage save(ChatMessage msg) {
        return repo.save(msg);
    }

    public List<ChatMessage> getConversation(Long rideId, String userA, String userB) {
        return repo.findConversation(rideId, userA, userB);
    }
}