package com.lastquestionsoft.lastquestion.ui;

import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.ui.screens.DiplomacyScreen;
import com.lastquestionsoft.lastquestion.ui.screens.EmpireScreen;
import com.lastquestionsoft.lastquestion.ui.screens.IntelScreen;
import com.lastquestionsoft.lastquestion.ui.screens.OptionsScreen;
import com.lastquestionsoft.lastquestion.ui.screens.ResearchScreen;
import com.lastquestionsoft.lastquestion.ui.screens.SystemBuildScreen;
import com.lastquestionsoft.lastquestion.ui.screens.TradeScreen;
import com.lastquestionsoft.lastquestion.ui.screens.UniverseRenderer;

public enum UIButtonType {
	OPTIONS("BTN_OPTIONS", new UIButtonListeners(OptionsScreen.class)),
	GALAXY_MAP_BUTTON("BTN_GALAXY", new UIButtonListeners(UniverseRenderer.class)),
	SYSTEM_VIEW_BUTTON("BTN_SYSTEM", new UIButtonListeners(SystemBuildScreen.class)),
	RESEARCH_BUTTON("BTN_RESEARCH", new UIButtonListeners(ResearchScreen.class)),
	INTELLIGENCE_BUTTON("BTN_SECURITY", new UIButtonListeners(IntelScreen.class)),
	DIPLOMACY_BUTTON("BTN_DIPLOMACY", new UIButtonListeners(DiplomacyScreen.class)),
	TRADE_BUTTON("BTN_TRADE", new UIButtonListeners(TradeScreen.class)),
	EMPIRE_OVERVIEW_BUTTON("BTN_EMPIRE", new UIButtonListeners(EmpireScreen.class)),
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
