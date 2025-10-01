package com.Games.Solitaire.font;

public enum FontType {

    // RBB is Roboto Bold
    FONT("ft");
    private String name;

    FontType(String name) {
        this.name = name;
    }

    public String value() {
        return name;
    }
}
