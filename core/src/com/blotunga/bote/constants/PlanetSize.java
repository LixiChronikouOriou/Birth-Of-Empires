package com.blotunga.bote.constants;

import com.badlogic.gdx.utils.IntMap;
import com.blotunga.bote.utils.RandUtil;

public enum PlanetSize {
    SMALL(0, 20.0f),
    NORMAL(1, 17.0f),
    BIG(2, 13.0f),
    GIANT(3, 10.0f);

    private int size;
    private float scale;
    private static final IntMap<PlanetSize> intToTypeMap = new IntMap<PlanetSize>();

    private PlanetSize(int size, float scale) {
        this.size = size;
        this.scale = scale;
    }

    static {
        for (PlanetSize ps : PlanetSize.values()) {
            intToTypeMap.put(ps.size, ps);
        }
    }

    public int getSize() {
        return size;
    }

    public float getScale() {
        return scale;
    }

    public static PlanetSize getRandomSize() {
        return fromInt((int) Math.floor(RandUtil.random() * PlanetSize.values().length));
    }

    public static PlanetSize fromInt(int i) {
        PlanetSize ps = intToTypeMap.get(i);
        return ps;
    }
}
