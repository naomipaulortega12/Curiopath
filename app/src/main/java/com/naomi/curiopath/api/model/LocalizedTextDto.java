package com.naomi.curiopath.api.model;

public class LocalizedTextDto {
    private String text;
    private String languageCode;

    public LocalizedTextDto() {
    }

    public LocalizedTextDto(String text, String languageCode) {
        this.text = text;
        this.languageCode = languageCode;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }
}
