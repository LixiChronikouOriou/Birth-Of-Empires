package com.blotunga.bote.constants;

public enum Difficulties {
    BABY(1.5f, "baby"),
    EASY(1.0f, "easy"),
    NORMAL(0.5f, "normal"),
    HARD(0.33f, "hard"),
    IMPOSSIBLE(0.2f, "impossible");

    private float level;
    private String name;

    private Difficulties(float level, String name) {
        this.level = level;
        this.name = name;
    }

    public float getLevel() {
        return level;
    }

    public String getName() {
        return name;
    }
}
