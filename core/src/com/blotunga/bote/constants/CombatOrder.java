package com.blotunga.bote.constants;

public enum CombatOrder {
    NONE(-1, ""),
    USER(0, ""),
    HAILING(1, ""),
    RETREAT(2,""),
    AUTOCOMBAT(3, "");

    private int type;
    private String name; // StringDB entry

    private CombatOrder(int type, String name) {
        this.type = type;
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public String getName() {
        return name;
    }
}