package com.blotunga.bote.constants;

public enum CombatTactics {
    CT_ATTACK(0, "ATTACK_ORDER", "tactic_attack"),
    CT_AVOID(1, "AVOID_ORDER", "tactic_avoid"),
    CT_RETREAT(2, "", "tactic_retreat");

    private int type;
    private String name; // StringDB entry
    private String imgName;

    private CombatTactics(int type, String name, String imgName) {
        this.type = type;
        this.name = name;
        this.imgName = imgName;
    }

    public int getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getImgName() {
        return imgName;
    }
}
