package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public enum UIButtonType {
	GALAXY_MAP_BUTTON("Galaxy Map", new UIButtonListeners.GalaxyMapButtonListener()),
	SYSTEM_VIEW_BUTTON("System View", new UIButtonListeners.SystemViewButtonListener()),
	RESEARCH_BUTTON("Research", new UIButtonListeners.ResearchButtonListener()),
	INTELLIGENCE_BUTTON("Intelligence", new UIButtonListeners.IntelligenceButtonListener()),
	DIPLOMACY_BUTTON("Diplomacy", new UIButtonListeners.DiplomacyButtonListener()),
	TRADE_BUTTON("Trade", new UIButtonListeners.TradeButtonListener()),
	EMPIRE_OVERVIEW_BUTTON("Empire Overview", new UIButtonListeners.EmpireOverviewButtonListener()),
	OPTIONS("Options", new UIButtonListeners.OptionsButtonListener()),
	END_TURN("End Turn", new UIButtonListeners.EndTurnButtonListener());

	private String label;
	private ClickListener listener;
	UIButtonType(String label, ClickListener listener) {
		this.label = label;
		this.listener = listener;
	}
	public String getLabel() {
		return label;
	}
	public ClickListener getListener() {
		return listener;
	}
}
