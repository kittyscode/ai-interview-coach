package com.kd.interviewcoach;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiClient {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestClient client = RestClient.create();
    private final ObjectMapper mapper = new ObjectMapper();
    public String ask(String prompt, boolean json) {
        return ask(prompt, json, 0.7);
    }



    public String ask(String prompt, boolean json, double temperature) {
        Map<String, Object> body = new HashMap<>();
        body.put("contents",
                List.of(Map.of("parts", List.of(Map.of("text", prompt)))));

        Map<String, Object> config = new HashMap<>();
        config.put("temperature", temperature);
        if (json) {
            config.put("responseMimeType", "application/json");
        }
        body.put("generationConfig", config);
        String raw = client.post()
                .uri("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent")
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        return mapper.readTree(raw)
                .at("/candidates/0/content/parts/0/text")
                .asString();
    }

    public float[] embed(String text){
        Map<String,Object> body=new HashMap<>();
        body.put("content",Map.of("parts",List.of(Map.of("text",text))));
        body.put("outputDimensionality",768);

        String raw=client.post()
                .uri("https://generativelanguage.googleapis.com/v1beta/models/gemini-embedding-001:embedContent")
                .header("x-goog-api-key",apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
        JsonNode values=mapper.readTree(raw).at("/embedding/values");
        float[] result=new float[values.size()];
        for(int i=0;i<values.size();i++){
            result[i]=(float)values.get(i).asDouble();
        }

        return result;
    }
}