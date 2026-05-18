package com.example.nlp_dialogue_service.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "dialog_messages")
@Data
@NoArgsConstructor
public class DialogMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sessionId;   // Ідентифікатор поточної сесії/діалогу
    private String sender;      // USER або BOT

    @Column(length = 1000)
    private String text;        // Текст повідомлення
    private String intent;      // Визначений намір (для USER) або відповідь (для BOT)
    private LocalDateTime timestamp;

    public DialogMessage(String sessionId, String sender, String text, String intent) {
        this.sessionId = sessionId;
        this.sender = sender;
        this.text = text;
        this.intent = intent;
        this.timestamp = LocalDateTime.now();
    }
}