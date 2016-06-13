package com.blotunga.bote.ui.mainmenu;

public enum MainMenuButtonType {
    BTN_NEW_GAME("NEWGAME", "NEWGAMETT"),
    BTN_LOAD_GAME("LOADGAME", "LOADGAMETT"),
    BTN_ACHIEVEMENTS("ACHIEVEMENTS", "ACHIEVEMENTSTT"),
    BTN_CREDITS("CREDITS", "CREDITSTT"),
    BTN_EXIT("LEAVE", "LEAVETT");

    private String name;
    private String tooltip;

    MainMenuButtonType(String name, String tooltip) {
        this.name = name;
        this.tooltip = tooltip;
    }

    public String getName() {
        return name;
    }

    public String getTooltip() {
        return tooltip;
    }
}
