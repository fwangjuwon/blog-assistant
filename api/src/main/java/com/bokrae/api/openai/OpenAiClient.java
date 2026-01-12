package com.bokrae.api.openai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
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

    /**
     * @return 모델이 만든 "JSON 문자열(오브젝트 1개)" 그대로 반환
     */
    public String generateJson(String systemMsg, String userMsg) {
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY 환경변수가 비어있음");
        }

        Map<String, Object> schema = Map.of(
                "type", "object",
                "additionalProperties", false,
                "properties", Map.of(
                        "title", Map.of("type", "string"),
                        "plainText", Map.of("type", "string"),
                        "html", Map.of("type", "string")
                ),
                "required", List.of("title", "plainText", "html")
        );

        Map<String, Object> body = new HashMap<>();
        body.put("model", props.getModel());

        // ✅ SYSTEM/USER를 "문자열로 흉내"내지 말고 진짜 메시지 배열로 보냄
        body.put("input", List.of(
                Map.of("role", "system", "content", systemMsg),
                Map.of("role", "user", "content", userMsg)
        ));

        // ✅ Structured Outputs: Responses에서는 text.format 사용 + strict:true  :contentReference[oaicite:1]{index=1}
        body.put("text", Map.of(
                "format", Map.of(
                        "type", "json_schema",
                        "name", "blog_post",
                        "strict", true,
                        "schema", schema
                )
        ));

        // 필요하면 조정
        body.put("max_output_tokens", 2200);
        body.put("store", false);

        String rawJson = restClient.post()
                .uri("/responses")
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = om.readTree(rawJson);

            // ✅ Responses API는 output_text 헬퍼 필드가 있을 수 있음  :contentReference[oaicite:2]{index=2}
            JsonNode outputText = root.get("output_text");
            if (outputText != null && !outputText.isNull()) {
                String s = outputText.asText();
                if (s != null && !s.isBlank()) return s.trim();
            }

            // ✅ fallback: output[].content[].text 합치기
            String extracted = extractTextFromOutputArray(root).trim();
            if (!extracted.isBlank()) return extracted;

            throw new IllegalStateException("OpenAI 응답에서 텍스트를 찾지 못함");
        } catch (Exception e) {
            throw new RuntimeException("OpenAI 응답 파싱 실패: " + e.getMessage(), e);
        }
    }

    private String extractTextFromOutputArray(JsonNode root) {
        StringBuilder sb = new StringBuilder();
        JsonNode output = root.path("output");
        if (!output.isArray()) return "";

        for (JsonNode item : output) {
            JsonNode content = item.path("content");
            if (!content.isArray()) continue;
            for (JsonNode c : content) {
                JsonNode textNode = c.get("text");
                if (textNode != null && !textNode.isNull()) {
                    sb.append(textNode.asText());
                }
            }
        }
        return sb.toString();
    }
}
