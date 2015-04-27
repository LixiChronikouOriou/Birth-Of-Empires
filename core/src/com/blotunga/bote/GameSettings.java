package com.blotunga.bote;

public class GameSettings {
	//stuff that can be modified at any time
	public boolean drawGrid;
    public boolean drawRoutes;
	public boolean showStarSystemNames;
	public float musicVolume;
	public float effectsVolume;
	public boolean autoSave;
	
	public GameSettings() {
    	drawGrid = false;
        drawRoutes = true;
    	showStarSystemNames = true;
    	musicVolume = 0.6f;
    	effectsVolume = 1.0f;
    	autoSave = true;
	}
	public GameSettings(GameSettings other) {
    	drawGrid = other.drawGrid;
        drawRoutes = other.drawRoutes;
    	showStarSystemNames = other.showStarSystemNames;
    	musicVolume = other.musicVolume;
    	effectsVolume = other.effectsVolume;
    	autoSave = other.autoSave;
	}
}
