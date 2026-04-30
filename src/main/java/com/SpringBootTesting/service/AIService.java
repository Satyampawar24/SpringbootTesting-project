package com.SpringBootTesting.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AIService {

    private final String OLLAMA_URL = "http://localhost:11434/api/generate";

    public String generateTestCase(String prompt) {

        RestTemplate restTemplate = new RestTemplate();

        Map<String, Object> request = Map.of(
                "model", "gemma3:4b",
                "prompt", prompt,
                "stream", false
        );

        Map response = restTemplate.postForObject(OLLAMA_URL, request, Map.class);

        return response.get("response").toString();
    }
}