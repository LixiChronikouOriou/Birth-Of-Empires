package com.blotunga.bote.constants;

public enum TutorialType {
    TGALAXYMAP(0),
    TSYSTEMBUILDMENU(1),
    TRESEARCHMENU(2),
    TDIPLOMACYMENU(3),
    TEMPIREMENU(4),
    TINTELMENU(5),
    TSHIPORDER(6),
    TINITIALSETTINGS(7),
    TSHIPDESIGN(8);

    private int type;

    private TutorialType(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }
}
