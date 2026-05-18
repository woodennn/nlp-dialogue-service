package com.example.nlp_dialogue_service.service;

import com.example.nlp_dialogue_service.model.DialogMessage;
import com.example.nlp_dialogue_service.repository.DialogRepository;
import opennlp.tools.doccat.*;
import opennlp.tools.tokenize.SimpleTokenizer;
import opennlp.tools.util.ObjectStream;
import opennlp.tools.util.PlainTextByLineStream;
import opennlp.tools.util.TrainingParameters;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class NlpDialogueService {

    private DoccatModel intentModel;
    private final DialogRepository dialogRepository;

    public NlpDialogueService(DialogRepository dialogRepository) {
        this.dialogRepository = dialogRepository;
    }

    @PostConstruct
    @SuppressWarnings("unused")
    public void initIntentClassifier() {
        try {
            String trainingData = """
                GREETING hello hi hey good morning greetings
                BYE goodbye bye see you later farewell exit
                STATUS how are you how it goes everything fine status
                HELP help me need assistance support options commands
                """;

            InputStream dataStream = new ByteArrayInputStream(trainingData.getBytes(StandardCharsets.UTF_8));
            ObjectStream<String> lineStream = new PlainTextByLineStream(() -> dataStream, StandardCharsets.UTF_8);
            ObjectStream<DocumentSample> sampleStream = new DocumentSampleStream(lineStream);

            TrainingParameters params = new TrainingParameters();
            params.put(TrainingParameters.ITERATIONS_PARAM, "50");
            params.put(TrainingParameters.CUTOFF_PARAM, "1");

            this.intentModel = DocumentCategorizerME.train("en", sampleStream, params, new DoccatFactory());
        } catch (IOException e) {
            throw new RuntimeException("Error training Intent Classifier model", e);
        }
    }

    public String detectIntent(String text) {
        DocumentCategorizerME categorizer = new DocumentCategorizerME(this.intentModel);
        String[] tokens = SimpleTokenizer.INSTANCE.tokenize(text.toLowerCase());
        double[] outcomes = categorizer.categorize(tokens);
        return categorizer.getBestCategory(outcomes);
    }

    // 3. Обробка запиту користувача, збереження в БД та генерація відповіді діалогової моделі
    public DialogMessage processUserMessage(String sessionId, String userText) {
        // Визначення наміру користувача
        String intent = detectIntent(userText);

        // Збереження репліки користувача в БД
        DialogMessage userMessage = new DialogMessage(sessionId, "USER", userText, intent);
        dialogRepository.save(userMessage);

        // Генерація відповіді на основі визначеного наміру (Діалогова модель)
        String botReply = switch (intent) {
            case "GREETING" -> "Hello! I am your Spring Boot NLP Assistant. How can I help you today?";
            case "BYE" -> "Goodbye! Have a great day ahead.";
            case "STATUS" -> "I am functioning perfectly. Ready to analyze your text patterns.";
            case "HELP" -> "Available intents I can handle: greetings, goodbye, system status, and help checks.";
            default -> "I am sorry, I can't recognize your intent clearly. Try using help keywords.";
        };

        // Збереження репліки бота в БД
        DialogMessage botMessage = new DialogMessage(sessionId, "BOT", botReply, intent);
        dialogRepository.save(botMessage);

        return botMessage; // Повертаємо останню репліку бота для клієнта
    }

    // 4. Отримання повної історії чату з БД за ідентифікатором сесії
    public List<DialogMessage> getSessionHistory(String sessionId) {
        return dialogRepository.findBySessionIdOrderByTimestampAsc(sessionId);
    }
}