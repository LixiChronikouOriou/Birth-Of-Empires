package com.blotunga.bote.constants;

import com.badlogic.gdx.utils.IntMap;

public enum ShipSpecial {
    NONE(0),
    ASSULTSHIP(1),
    BLOCKADESHIP(2),
    COMMANDSHIP(3),
    COMBATTRACTORBEAM(4),
    DOGFIGHTER(5),
    DOGKILLER(6),
    PATROLSHIP(7),
    RAIDER(8),
    SCIENCEVESSEL(9);

    int type;
    private static final IntMap<ShipSpecial> intToTypeMap = new IntMap<ShipSpecial>();

    private ShipSpecial(int type) {
        this.type = type;
    }

    static {
        for (ShipSpecial ss : ShipSpecial.values()) {
            intToTypeMap.put(ss.type, ss);
        }
    }

    public int getType() {
        return type;
    }

    public static ShipSpecial fromInt(int i) {
        ShipSpecial ss = intToTypeMap.get(i);
        return ss;
    }
}
