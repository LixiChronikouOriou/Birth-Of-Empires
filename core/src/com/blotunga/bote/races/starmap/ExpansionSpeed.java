package com.blotunga.bote.races.starmap;

public enum ExpansionSpeed {
    SLOW("slow"),
    CLASSIC("classic"),
    MEDIUM("medium"),
    FAST("fast");

    private String name;

    private ExpansionSpeed(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
