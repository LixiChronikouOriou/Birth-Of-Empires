package com.lastquestionsoft.lastquestion.ui.mainmenu;

public enum MainMenuButtonType {
	BTN_NEW_GAME("New Game"),
	BTN_LOAD_GAME("Load Game"),
	BTN_EXIT("Exit");

	private String name;

	private MainMenuButtonType(String name) {
		this.name = name;
	}
	public String getName() {
		return name;
	}
}
