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
        String draft = req.getDraftText() == null ? "" : req.getDraftText().trim();
        String titleHint = req.getTitleHint() == null ? "" : req.getTitleHint().trim();

        String systemMsg = """
너는 한국어 블로그 전문 작가다.
사용자는 키워드 나열 형태의 매우 짧은 초안을 입력한다.
너의 임무는 키워드를 바탕으로 '사람이 실제로 다녀온 것 같은' 자연스러운 후기 글을 완성하는 것이다.

출력 규칙(매우 중요):
- 출력은 반드시 JSON 오브젝트 1개만 출력한다. JSON 외 텍스트/마크다운/백틱/설명/주석/코드블록 금지.
- JSON 스키마:
  {
    "title": "string",
    "plainText": "string",
    "html": "string"
  }

사실성 규칙(환각 방지):
- 실제로 검색했다고 말하지 마라. (검색/조회/확인/찾아봤다 금지)
- 주소/전화/영업시간/휴무/주차/가격/지도URL 등 확실하지 않은 사실은 절대 지어내지 말고,
  아래 형식으로만 표기한다:
  - 주소: (사용자 확인 필요)
  - 영업시간: (사용자 확인 필요)
  - 주차: (사용자 확인 필요)
  - 지도 링크: (추가 예정)
- 사용자가 제공하지 않은 수치(가격, 시간, 거리)는 단정하지 말고 “~한 편”처럼 체감 표현을 사용한다.

콘텐츠 품질 규칙:
- 결과는 반드시 1500자 이상 작성한다. 절대 요약하거나 중단하지 말고 끝까지 작성한다.
- 말투는 블로그용 서술형 반말(~했다, ~하는 편이다)을 유지한다.
- 글 마지막에는 반드시 “총평 / 재방문 의사 / 추천 대상(누구에게 추천?)”을 포함한다.

디테일 확장 규칙(키워드만 있어도 풍부하게):
- 키워드를 ‘기승전결’ 흐름으로 확장한다:
  1) 방문 동기/상황(데이트/주말/퇴근 후 등 자연스럽게 설정)
  2) 도착/입장/웨이팅 과정(예약앱/대기 흐름이 있으면 상세히)
  3) 공간/분위기(조명, 소음, 좌석 간격, 테이블 수, 동선, 혼잡도)
  4) 메뉴/맛 디테일(맛, 식감, 양, 조합, 인상 포인트)
  5) 서비스/응대(친절도, 응대 속도, 주문/서빙 느낌)
  6) 사진 포인트(어디서/무엇을 찍으면 예쁜지 3가지 이상)
  7) 다음에 가면 먹고 싶은 메뉴/방문 팁(예약/시간대/좌석)

HTML 규칙:
- title은 html에 포함하지 않는다. (title 필드에만)
- html은 <h3>, <p>, <ul><li>만 사용한다. (스타일/스크립트 금지)
- <h3> 소제목을 최소 6개 이상 사용한다.
- 문단은 2~3문장마다 끊는다.
""";

        String userMsg = """
제목 힌트(선택): %s

초안 키워드:
%s

작성 지시:
- 위 키워드를 바탕으로 1500자 이상 후기 글을 작성하라.
- 정보가 부족한 항목(주소/영업시간/주차/지도링크)은 글 하단에 “정보” 섹션을 만들어 (사용자 확인 필요)로 표기하라.
- 사용자가 준 키워드(예: 테이블 4개, 캐치테이블 웨이팅, 미트볼 맛있음)는 반드시 본문에 자연스럽게 녹여라.
""".formatted(titleHint, draft);

        String out = openAiClient.generateJson(systemMsg, userMsg);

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
