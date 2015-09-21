package com.blotunga.bote.constants;

import com.badlogic.gdx.utils.IntMap;

public enum ShipSize {
    SMALL(0, "SMALL"),
    NORMAL(1, "MIDDLE"),
    BIG(2, "BIG"),
    HUGE(3, "HUGE");

    int size;
    String name; // StringDB entry
    private static final IntMap<ShipSize> intToTypeMap = new IntMap<ShipSize>();

    private ShipSize(int size, String name) {
        this.size = size;
        this.name = name;
    }

    static {
        for (ShipSize sz : ShipSize.values()) {
            intToTypeMap.put(sz.size, sz);
        }
    }

    public int getSize() {
        return size;
    }

    public String getName() {
        return name;
    }

    public static ShipSize fromInt(int i) {
        ShipSize sz = intToTypeMap.get(i);
        return sz;
    }
}
