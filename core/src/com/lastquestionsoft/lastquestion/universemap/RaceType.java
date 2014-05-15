package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.graphics.Color;

public enum RaceType {
	HUMANS("Humans", Color.GREEN, true),
	KERALANS("Keralans", Color.YELLOW, true),
	BAGELANS("Bagelans", Color.ORANGE, true),
	KODIAK("Kodiak", Color.RED, true),
	WOLTARANS("Woltarans", Color.BLUE, true),
	SILICATES("Silicates", Color.DARK_GRAY, true),
	MINORS("Minor Race", Color.CYAN, false);

	private String name;
	private Color color;
	private boolean majorRace;
	private RaceType(String name, Color defaultColor, boolean majorRace) {
		this.name = name;
		this.color = defaultColor;
		this.majorRace = majorRace;
	}
	public String getName() {
		return name;
	}
	public Color getColor(){
		return color;
	}
	public boolean isMajorRace() {
		return majorRace;
	}
}
