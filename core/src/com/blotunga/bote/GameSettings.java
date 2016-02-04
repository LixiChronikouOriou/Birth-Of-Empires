package com.blotunga.bote;

import java.util.Arrays;

import com.blotunga.bote.constants.TutorialType;

public class GameSettings {
    //stuff that can be modified at any time
    public boolean drawGrid;
    public boolean drawRoutes;
    public boolean showStarSystemNames;
    public float musicVolume;
    public float effectsVolume;
    public boolean autoSave;
    public String backgroundMod; // - empty if texture fits, mediumres otherwise
    private int memprofile; //0 - disable preload, 1 - enable preload, 2 - lowmemprofile
    public boolean useCompressedSave; //initialized with false, but saved with true after saves are converted
    public boolean[] tutorialSeen;
    public boolean showScanRange;

    public GameSettings() {
        drawGrid = false;
        drawRoutes = true;
        showStarSystemNames = true;
        musicVolume = 0.6f;
        effectsVolume = 1.0f;
        autoSave = true;
        memprofile = 0;
        setDisablePreload();
        backgroundMod = "mediumres/";
        useCompressedSave = true;
        tutorialSeen = new boolean[TutorialType.values().length];
        Arrays.fill(tutorialSeen, false);
        showScanRange = false;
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
        //clone can't be used because new tutorials might be added in the future
        tutorialSeen = new boolean[TutorialType.values().length];
        Arrays.fill(tutorialSeen, false);
        for(int i = 0; i < other.tutorialSeen.length; i++)
            tutorialSeen[i] = other.tutorialSeen[i];
        showScanRange = other.showScanRange;
    }

    public void setEnablePreload() {
        memprofile &= ~1;
    }

    public void setDisablePreload() {
        memprofile |= 1;
    }

    public boolean isPreload() {
        return (memprofile & 1) == 0;
    }

    public void setEnableLowMemProfile() {
        memprofile |= 2;
    }

    public void setDisableLowMemProfile() {
        memprofile &= ~2;
    }

    public boolean isLowMemProfile() {
        return ((memprofile & 2) != 0) && isPreload();
    }
}
