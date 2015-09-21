package com.blotunga.bote.constants;

public enum PlayerRaces {
    NOBODY(0),
    MAJOR1(1),
    MAJOR2(2),
    MAJOR3(3),
    MAJOR4(4),
    MAJOR5(5),
    MAJOR6(6),
    UNKNOWNRACE(7),
    MINORNUMBER(255);

    private int type;

    private PlayerRaces(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }
}
