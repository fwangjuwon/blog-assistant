package com.bokrae.api.posts.dto;

import jakarta.validation.constraints.NotBlank;

public class GeneratePostRequest {

    @NotBlank
    private String draftText;

    private String titleHint;

    public String getDraftText() {
        return draftText;
    }

    public void setDraftText(String draftText) {
        this.draftText = draftText;
    }

    public String getTitleHint() {
        return titleHint;
    }

    public void setTitleHint(String titleHint) {
        this.titleHint = titleHint;
    }
}
