package com.example.nlp_dialogue_service.repository;

import com.example.nlp_dialogue_service.model.DialogMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DialogRepository extends JpaRepository<DialogMessage, Long> {
    // Пошук історії повідомлень для конкретної сесії, відсортований за часом
    List<DialogMessage> findBySessionIdOrderByTimestampAsc(String sessionId);
}