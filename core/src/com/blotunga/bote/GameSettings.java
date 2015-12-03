package com.blotunga.bote;

public class GameSettings {
    //stuff that can be modified at any time
    public boolean drawGrid;
    public boolean drawRoutes;
    public boolean showStarSystemNames;
    public float musicVolume;
    public float effectsVolume;
    public boolean autoSave;
    public String backgroundMod; // - empty if texture fits, mediumres otherwise
    private int memprofile; //0 - high mem, 1 - low mem
    public boolean useCompressedSave; //initialized with false, but saved with true after saves are converted
    public transient boolean useMipMaps; //doesn't has to be serialized

    public GameSettings() {
        drawGrid = false;
        drawRoutes = true;
        showStarSystemNames = true;
        musicVolume = 0.6f;
        effectsVolume = 1.0f;
        autoSave = true;
        memprofile = 1;
        backgroundMod = "mediumres/";
        useCompressedSave = true;
        useMipMaps = true;
    }

    public GameSettings(GameSettings other) {
        drawGrid = other.drawGrid;
        drawRoutes = other.drawRoutes;
        showStarSystemNames = other.showStarSystemNames;
        musicVolume = other.musicVolume;
        effectsVolume = other.effectsVolume;
        autoSave = other.autoSave;
        memprofile = other.memprofile;
        backgroundMod = other.backgroundMod;
        useCompressedSave = other.useCompressedSave;
        useMipMaps = other.useMipMaps;
    }

    public void setHighMemProfile() {
        memprofile = 0;
    }

    public void setLowMemProfile() {
        memprofile = 1;
    }

    public boolean isLowMemProfile() {
        return memprofile == 1;
    }
}
