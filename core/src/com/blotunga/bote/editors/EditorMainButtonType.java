package com.blotunga.bote.editors;

public enum EditorMainButtonType {
    BTN_EDIT_SHIPS("SHIPS"),
    BTN_EDIT_BUILDINGS("BUILDINGS"),
    BTN_EDIT_TROOPS("TROOPS"),
    BTN_EDIT_MINOR_RACES("MINOR_RACES"),
    BTN_EXIT("LEAVE");

    private String name;

    EditorMainButtonType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}