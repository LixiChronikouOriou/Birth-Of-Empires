package com.blotunga.bote.constants;

import com.badlogic.gdx.utils.IntMap;

public enum RaceProperty {
    NOTHING_SPECIAL(0),
    FINANCIAL(1),
    WARLIKE(2),
    AGRARIAN(3),
    INDUSTRIAL(4),
    SECRET(5),
    SCIENTIFIC(6),
    PRODUCER(7),
    PACIFIST(8),
    SNEAKY(9),
    SOLOING(10),
    HOSTILE(11);

    private static final IntMap<RaceProperty> intToTypeMap = new IntMap<RaceProperty>();

    private int type;

    private RaceProperty(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }

    static {
        for (RaceProperty rp : RaceProperty.values()) {
            intToTypeMap.put(rp.type, rp);
        }
    }

    public static RaceProperty fromInt(int i) {
        RaceProperty at = intToTypeMap.get(i);
        return at;
    }
}
