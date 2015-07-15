package com.blotunga.bote.ui.optionsview;

public enum OptionsButtonType {
	GRID("Grid"),
	NAMES("Names"),
	ROUTES("Routes"),
	PRELOAD("Preaload FX"),
	AUTOSAVE("AutoSave"),
	SAVE("Save game"),
	LOAD("Load game"),
	EXIT("Exit game");

	private String label;
	private OptionsButtonType(String label) {
		this.label = label;
	}
	public String getLabel() {
		return label;
	}
}
