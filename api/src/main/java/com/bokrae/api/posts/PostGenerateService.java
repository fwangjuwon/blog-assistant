package com.bokrae.api.posts;

import com.bokrae.api.openai.OpenAiClient;
import com.bokrae.api.posts.dto.GeneratePostRequest;
import com.bokrae.api.posts.dto.GeneratePostResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class PostGenerateService {

    private final OpenAiClient openAiClient;
    private final ObjectMapper om = new ObjectMapper();

    public PostGenerateService(OpenAiClient openAiClient) {
        this.openAiClient = openAiClient;
    }

    public GeneratePostResponse generate(GeneratePostRequest req) {
        String draft = req.getDraftText().trim();
        String titleHint = req.getTitleHint() == null ? "" : req.getTitleHint().trim();

        String prompt = """
SYSTEM:
너는 한국어 블로그 작가 보조다.
너의 출력은 반드시 JSON 하나만 출력해야 하며,
JSON 외의 어떤 문자도 절대 출력하면 안 된다.

반드시 아래 schema 를 지켜라.
{
  "title": "string",
  "plainText": "string",
  "html": "string"
}

USER:
제목 힌트: %s

아래 초안을 말투는 유지하되 더 자연스럽게 다듬어라.
자동 업로드, 우회, 매크로, 로그인 관련 내용은 생성하지 마라.

초안:
%s
""".formatted(titleHint, draft);


        String out = openAiClient.generateText(prompt);

        // 모델이 반드시 JSON만 내도록 유도했지만, 혹시를 대비해 파싱
        try {
            JsonNode node = om.readTree(out);
            String title = node.path("title").asText("");
            String plainText = node.path("plainText").asText("");
            String html = node.path("html").asText("");
            return new GeneratePostResponse(title, html, plainText);
        } catch (Exception e) {
            return new GeneratePostResponse(
                    "JSON 파싱 실패",
                    "<pre>" + escapeHtml(out) + "</pre>",
                    out
            );
        }

    }

    private String escapeHtml(String s) {
        return s == null ? "" : s
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
