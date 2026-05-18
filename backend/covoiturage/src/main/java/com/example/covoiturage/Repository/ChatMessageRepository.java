package com.example.covoiturage.Repository;

import com.example.covoiturage.Model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// repository/ChatMessageRepository.java
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // All messages for a ride between two specific users
    @Query("""
        SELECT m FROM ChatMessage m
        WHERE m.rideId = :rideId
          AND (
            (m.senderUsername = :userA AND m.receiverUsername = :userB)
            OR
            (m.senderUsername = :userB AND m.receiverUsername = :userA)
          )
        ORDER BY m.sentAt ASC
    """)
    List<ChatMessage> findConversation(
            @Param("rideId") Long rideId,
            @Param("userA") String userA,
            @Param("userB") String userB
    );
}