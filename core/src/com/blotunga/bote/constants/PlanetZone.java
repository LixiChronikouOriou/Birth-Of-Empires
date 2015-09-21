package com.blotunga.bote.constants;

public enum PlanetZone {
    HOT(0),
    TEMPERATE(1),
    COOL(2);

    private int zone;

    private PlanetZone(int zone) {
        this.zone = zone;
    }

    public int getZone() {
        return zone;
    }
}
