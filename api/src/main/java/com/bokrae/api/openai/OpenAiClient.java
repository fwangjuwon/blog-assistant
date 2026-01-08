package com.bokrae.api.openai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class OpenAiClient {

    private final RestClient restClient;
    private final OpenAiProperties props;
    private final ObjectMapper om = new ObjectMapper();

    public OpenAiClient(RestClient openAiRestClient, OpenAiProperties props) {
        this.restClient = openAiRestClient;
        this.props = props;
    }

    public String generateText(String prompt) {
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY 환경변수가 비어있음");
        }

        // Responses API: POST /v1/responses with {model, input}
        // (문서 예시: model + input) :contentReference[oaicite:3]{index=3}
        Map<String, Object> body = Map.of(
                "model", props.getModel(),
                "input", prompt
        );

        String rawJson = restClient.post()
                .uri("/responses")
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey) // Bearer 인증 :contentReference[oaicite:4]{index=4}
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = om.readTree(rawJson);

            // output[0].content[0].type == "output_text" 인 text를 꺼내기
            JsonNode output = root.path("output");
            if (output.isArray()) {
                for (JsonNode item : output) {
                    JsonNode content = item.path("content");
                    if (content.isArray()) {
                        for (JsonNode c : content) {
                            if ("output_text".equals(c.path("type").asText())) {
                                String text = c.path("text").asText();
                                if (text != null && !text.isBlank()) return text;
                            }
                        }
                    }
                }
            }

            // 혹시 구조가 다를 경우 대비(최후 fallback)
            return root.toString();
        } catch (Exception e) {
            throw new RuntimeException("OpenAI 응답 파싱 실패: " + e.getMessage(), e);
        }
    }
}
