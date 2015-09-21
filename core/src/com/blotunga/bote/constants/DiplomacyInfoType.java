package com.blotunga.bote.constants;

public enum DiplomacyInfoType {
    DIPLOMACY_OFFER(0),
    DIPLOMACY_ANSWER(1),
    DIPLOMACY_TEXT(2);

    private int type;

    private DiplomacyInfoType(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }
}
