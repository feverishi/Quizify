package com.example.qaapp.controller;

import com.example.qaapp.model.QuestionList;
import com.example.qaapp.service.AiQuestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quiz")
@CrossOrigin(origins = "http://localhost:3000")
public class QuizController {

    private final AiQuestionService aiQuestionService;

    public QuizController(AiQuestionService aiQuestionService) {
        this.aiQuestionService = aiQuestionService;
    }

    @GetMapping("/start")
    public ResponseEntity<QuestionList> startQuiz(@RequestParam(defaultValue = "General Knowledge") String topic) {
        try {
            System.out.println("Received request for topic: " + topic);
            QuestionList questionList = aiQuestionService.generateQuestions(topic, 10);
            System.out.println("Generated " + questionList.questions().size() + " questions");
            return ResponseEntity.ok(questionList);
        } catch (Exception e) {
            // Log the error in a real application
            System.err.println("Error generating questions: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/test")
    public ResponseEntity<String> testGemini() {
        try {
            QuestionList result = aiQuestionService.generateQuestions("Science", 2);
            return ResponseEntity.ok("Test successful! Generated " + result.questions().size() + " questions. First question: " + 
                                   (result.questions().isEmpty() ? "None" : result.questions().get(0).text()));
        } catch (Exception e) {
            return ResponseEntity.ok("Test failed: " + e.getMessage());
        }
    }

    @GetMapping("/models")
    public ResponseEntity<String> listModels() {
        // This endpoint can help us see what models are available
        return ResponseEntity.ok("Check console logs for model attempts. Available models to try:\n" +
                "- gemini-1.5-flash\n" +
                "- gemini-1.5-pro\n" +
                "- gemini-pro (legacy)\n" +
                "The service will try each one automatically.");
    }
}
