package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.graphics.Color;

public class Race extends Entity {
	private final RaceType type;
	private boolean playerRace;
	private Color racialColor;

	public Race(RaceType type) {
		this(type.getName(), type);
	}
	public Race(String name, RaceType type) {
		this(name, type, false);
	}
	public Race(String name, RaceType type, boolean playerRace) {
		this(name, type, playerRace, type.getColor());
	}
	public Race(String name, RaceType type, boolean playerRace, Color racialColor) {
		super(name);
		this.racialColor = racialColor;
		this.type = type;
		this.playerRace = playerRace;
	}
	public boolean isMajorRace() {
		return type.isMajorRace();
	}
	public boolean isPlayerRace() {
		return playerRace;
	}
	public Color getColor() {
		return racialColor;
	}
}
