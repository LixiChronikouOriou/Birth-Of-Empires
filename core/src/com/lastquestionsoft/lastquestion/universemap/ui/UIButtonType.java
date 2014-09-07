package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public enum UIButtonType {
	GALAXY_MAP_BUTTON("BTN_GALAXY", new UIButtonListeners.GalaxyMapButtonListener()),
	SYSTEM_VIEW_BUTTON("BTN_SYSTEM", new UIButtonListeners.SystemViewButtonListener()),
	RESEARCH_BUTTON("BTN_RESEARCH", new UIButtonListeners.ResearchButtonListener()),
	INTELLIGENCE_BUTTON("BTN_SECURITY", new UIButtonListeners.IntelligenceButtonListener()),
	DIPLOMACY_BUTTON("BTN_DIPLOMACY", new UIButtonListeners.DiplomacyButtonListener()),
	TRADE_BUTTON("BTN_TRADE", new UIButtonListeners.TradeButtonListener()),
	EMPIRE_OVERVIEW_BUTTON("BTN_EMPIRE", new UIButtonListeners.EmpireOverviewButtonListener()),
	OPTIONS("BTN_OPTIONS", new UIButtonListeners.OptionsButtonListener()),
	END_TURN("BTN_ROUNDEND", new UIButtonListeners.EndTurnButtonListener());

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
