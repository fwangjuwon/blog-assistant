package com.bokrae.api.posts.dto;

public class GeneratePostResponse {

    private String title;
    private String html;
    private String plainText;

    public GeneratePostResponse(String title, String html, String plainText) {
        this.title = title;
        this.html = html;
        this.plainText = plainText;
    }

    public String getTitle() {
        return title;
    }

    public String getHtml() {
        return html;
    }

    public String getPlainText() {
        return plainText;
    }
}
