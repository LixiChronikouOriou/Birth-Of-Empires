package com.blotunga.bote.constants;

public enum Aliens {
    IONISIERENDES_GASWESEN("Ionisierendes Gaswesen"),
    GABALLIANER_SEUCHENSCHIFF("Gaballianer"),
    BLIZZARD_PLASMAWESEN("Blizzard-Plasmawesen"),
    MORLOCK_RAIDER("Morlock-Raider"),
    EELEN_GUARD("Ehlen"),
    BOSEANER("Boseaner"),
    KAMPFSTATION("Kampfstation"),
    KRYONITWESEN("Kryonitwesen"),
    MIDWAY_ZEITREISENDE("Midway-Zeitreisende"),
    ANAEROBE_MAKROBE("Anaerobe Makrobe"),
    ISOTOPOSPHAERISCHES_WESEN("Isotoposphärisches Wesen");

    private String id;

    private Aliens(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
