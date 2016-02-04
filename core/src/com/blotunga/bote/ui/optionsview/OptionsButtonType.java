package com.blotunga.bote.ui.optionsview;

public enum OptionsButtonType {
    GRID("GRID"),
    NAMES("NAMES"),
    OPTION_SCAN("OPTION_SCAN"),
    ROUTES("ROUTES"),
    PRELOAD("PRELOAD_FX"),
    AUTOSAVE("AUTOSAVE"),
    SOUND("SOUND"),
    SAVE("SAVE"),
    LOAD("LOADGAME"),
    EXIT("LEAVE");

    private String label;

    private OptionsButtonType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
