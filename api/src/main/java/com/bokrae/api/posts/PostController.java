package com.bokrae.api.posts;

import com.bokrae.api.posts.dto.GeneratePostRequest;
import com.bokrae.api.posts.dto.GeneratePostResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {

    @PostMapping("/generate")
    public GeneratePostResponse generate(@Valid @RequestBody GeneratePostRequest req) {
        String draft = req.getDraftText().trim();

        String title = (req.getTitleHint() != null && !req.getTitleHint().isBlank())
                ? req.getTitleHint().trim()
                : "임시 제목: " + Math.min(draft.length(), 12) + "자 초안 기반";

        // mock 결과: 그냥 구조만 만들어서 돌려줌
        String plain = "✅ (MOCK) 네 초안 길이: " + draft.length() + "자\n\n"
                + "초안 요약(가짜): " + summarizeMock(draft);

        String html = """
                <h2>%s</h2>
                <p><strong>(MOCK)</strong> 아래는 초안을 기반으로 만든 예시 구조야.</p>
                <h3>1) 한 줄 요약</h3>
                <p>%s</p>
                <h3>2) 본문</h3>
                <p>%s</p>
                """.formatted(escapeHtml(title), escapeHtml(summarizeMock(draft)), escapeHtml(draft));

        return new GeneratePostResponse(title, html, plain);
    }

    private String summarizeMock(String draft) {
        // 초반 60자만 잘라서 요약처럼 보이게
        String s = draft.replace("\n", " ").trim();
        if (s.length() <= 60) return s;
        return s.substring(0, 60) + "...";
    }

    private String escapeHtml(String s) {
        return s == null ? "" : s
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
