package com.blotunga.bote.ui.databaseview;

public enum DatabaseMainButtonType {
    TECH_FIELDS("BTN_TECH"),
    OBJECT_DATABASE("BTN_OBJECTS");

    String label;
    private DatabaseMainButtonType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
