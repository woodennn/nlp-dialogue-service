package com.example.nlp_dialogue_service.controller;

import com.example.nlp_dialogue_service.model.DialogMessage;
import com.example.nlp_dialogue_service.service.NlpDialogueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dialogue")
public class DialogueController {

    private final NlpDialogueService dialogService;

    public DialogueController(NlpDialogueService dialogueService) {
        this.dialogService = dialogueService;
    }

    // Відправка репліки в чат
    @PostMapping("/chat")
    public ResponseEntity<DialogMessage> sendMessage(@RequestBody Map<String, String> request) {
        String sessionId = request.get("session_id");
        String text = request.get("text");

        DialogMessage botResponse = dialogService.processUserMessage(sessionId, text);
        return ResponseEntity.ok(botResponse);
    }

    // Отримання логів історії діалогу з бази даних
    @GetMapping("/history")
    public ResponseEntity<List<DialogMessage>> getHistory(@RequestParam String session_id) {
        return ResponseEntity.ok(dialogService.getSessionHistory(session_id));
    }
}