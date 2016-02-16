package com.blotunga.bote.constants;

public enum Difficulties {
    EASY(1.5f, "easy"),
    NORMAL(1.0f, "normal"),
    HARD(0.5f, "hard"),
    VERY_HARD(0.33f, "very hard"),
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
