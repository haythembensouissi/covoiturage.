package com.example.covoiturage.Auth.Controller;

import com.example.covoiturage.Dto.ChatMessageDTO;
import com.example.covoiturage.Model.ChatMessage;
import com.example.covoiturage.Service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.stream.Stream;

// controller/ChatController.java
@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    // REST: load history for a ride between two users
    // GET /api/chat/history?rideId=1&other=johndoe
    @GetMapping("/api/chat/history")
    public ResponseEntity<List<ChatMessage>> getHistory(
            @RequestParam Long rideId,
            @RequestParam String other,
            Principal principal) {          // Spring injects the authenticated user
        String me = principal.getName();
        return ResponseEntity.ok(chatService.getConversation(rideId, me, other));
    }

    // WebSocket: receive a message, save it, push to both users
    @MessageMapping("/chat/{rideId}")    // clients publish to /app/chat/{rideId}
    public void handleMessage(@DestinationVariable Long rideId,
                              @Payload ChatMessageDTO dto,
                              SimpMessageHeaderAccessor headerAccessor) {

        String sender = (String) headerAccessor.getSessionAttributes().get("username");

        ChatMessage msg = new ChatMessage();
        msg.setRideId(rideId);
        msg.setSenderUsername(sender);
        msg.setReceiverUsername(dto.getReceiverUsername());
        msg.setContent(dto.getContent());

        ChatMessage saved = chatService.save(msg);

        // Push to a per-conversation topic: /topic/chat/{rideId}/{userA}-{userB}
        // Sorted so both users subscribe to the same topic regardless of who sends
        String[] sorted = Stream.of(sender, dto.getReceiverUsername()).sorted().toArray(String[]::new);
        String topic = "/topic/chat/" + rideId + "/" + sorted[0] + "-" + sorted[1];
        messagingTemplate.convertAndSend(topic, saved);
    }
}