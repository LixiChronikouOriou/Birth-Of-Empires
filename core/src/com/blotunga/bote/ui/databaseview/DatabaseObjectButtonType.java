package com.blotunga.bote.ui.databaseview;

public enum DatabaseObjectButtonType {
    RESEARCH("BTN_RESEARCH"),
    DEVELOPMENT("BTN_DEVELOPMENT"),
    FOOD("BTN_FOOD"),
    ENERGY("BTN_ENERGY"),
    DEFENSE("BTN_DEFENSE"),
    RESOURCE("BTN_RESOURCE"),
    SHIPS("BTN_SHIPS"),
    TROOPS("BTN_TROOPS");

    String label;
    private DatabaseObjectButtonType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}