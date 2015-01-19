package com.lastquestionsoft.lastquestion.constants;

public enum Difficulties {
	BABY(1.5f),
	EASY(1.0f),
	NORMAL(0.5f),
	HARD(0.33f),
	IMPOSSIBLE(0.2f);
	private float level;
	private Difficulties(float level) {
		this.level = level;
	}
	public float getLevel() {
		return level;
	}
}
