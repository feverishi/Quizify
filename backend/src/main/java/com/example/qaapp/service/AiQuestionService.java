package com.example.qaapp.service;

import com.example.qaapp.model.Question;
import com.example.qaapp.model.QuestionList;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class AiQuestionService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    @Value("${gemini.api.key}")
    private String apiKey;
    
    @Value("${gemini.api.url}")
    private String apiUrl;

    public AiQuestionService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public QuestionList generateQuestions(String topic, int count) {
        // Check if API key is properly configured
        if (apiKey == null || apiKey.equals("PLACEHOLDER_API_KEY") || apiKey.trim().isEmpty() || apiKey.equals("your_gemini_api_key_here")) {
            System.err.println("ERROR: Gemini API key not configured!");
            System.err.println("Please edit your .env file and add your real Gemini API key:");
            System.err.println("  API_KEY=your_actual_gemini_api_key");
            System.err.println("Get your API key from: https://makersuite.google.com/app/apikey");
            return createFallbackQuestions(topic, count);
        }
        
        // Try different model endpoints in order of preference
        String[] modelUrls = {
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent",
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-pro:generateContent",
            "https://generativelanguage.googleapis.com/v1/models/gemini-pro:generateContent"
        };
        
        for (String modelUrl : modelUrls) {
            try {
                System.out.println("Trying model URL: " + modelUrl);
                QuestionList result = callGeminiAPI(modelUrl, topic, count);
                if (result != null && !result.questions().isEmpty() && 
                    !result.questions().get(0).text().contains("Sample question")) {
                    return result;
                }
            } catch (Exception e) {
                System.err.println("Failed with model URL " + modelUrl + ": " + e.getMessage());
            }
        }
        
        System.err.println("All model URLs failed, returning fallback questions");
        return createFallbackQuestions(topic, count);
    }
    
    private QuestionList callGeminiAPI(String modelUrl, String topic, int count) throws Exception {
        String prompt = String.format("""
            Generate %d unique trivia questions on the topic: %s
            
            Each question should:
            - Be interesting and challenging but not too obscure
            - Have a clear, factual answer
            - Cover different aspects of the topic
            
            IMPORTANT: Respond with valid JSON only, no additional text.
            
            Format your response as JSON that exactly matches this structure:
            {
                "questions": [
                    {
                        "text": "Question text here?",
                        "answer": "Answer text here"
                    }
                ]
            }
            """, count, topic);

        // Prepare Gemini API request
        Map<String, Object> requestBody = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(
                    Map.of("text", prompt)
                ))
            )
        );

        System.out.println("Making API call to: " + modelUrl + "?key=" + apiKey.substring(0, 10) + "...");

        // Make the API call
        String response = webClient.post()
                .uri(modelUrl + "?key=" + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        System.out.println("Raw API response: " + response);

        // Parse Gemini response
        JsonNode responseNode = objectMapper.readTree(response);
        
        // Check if there's an error in the response
        if (responseNode.has("error")) {
            throw new RuntimeException("API Error: " + responseNode.get("error"));
        }
        
        JsonNode candidatesNode = responseNode.path("candidates");
        if (candidatesNode.isEmpty()) {
            throw new RuntimeException("No candidates in response");
        }
        
        String content = candidatesNode
                .get(0)
                .path("content")
                .path("parts")
                .get(0)
                .path("text")
                .asText();

        System.out.println("Extracted content: " + content);

        // Clean up the response if it contains markdown formatting
        content = content.replaceAll("```json\\n?", "").replaceAll("```\\n?", "").trim();

        // Parse the JSON response to QuestionList
        return objectMapper.readValue(content, QuestionList.class);
    }
    
    private QuestionList createFallbackQuestions(String topic, int count) {
        // Check if it's an API key issue
        boolean isApiKeyIssue = apiKey == null || apiKey.equals("PLACEHOLDER_API_KEY") || 
                               apiKey.trim().isEmpty() || apiKey.equals("your_gemini_api_key_here");
        
        String errorPrefix = isApiKeyIssue ? 
            "⚠️ API Key Required: " : 
            "⚠️ API Error: ";
            
        String solution = isApiKeyIssue ?
            "Please edit your .env file and add your real Gemini API key" :
            "Check your internet connection and API key permissions";
        
        var questions = java.util.stream.IntStream.range(1, count + 1)
            .mapToObj(i -> new Question(
                errorPrefix + "Sample question " + i + " about " + topic + "?",
                "This is a sample answer " + i + ". " + solution
            ))
            .toList();
        
        return new QuestionList(questions);
    }
}
