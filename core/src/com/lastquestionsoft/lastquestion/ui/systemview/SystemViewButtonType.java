package com.lastquestionsoft.lastquestion.ui.systemview;

import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public enum SystemViewButtonType {
	BUILD_LIST_BUTTON("BTN_BUILDMENUE", new SystemViewButtonListeners.BuildListButtonListener()),
	SYSTEM_VIEW_BUTTON("BTN_WORKERSMENUE", new SystemViewButtonListeners.ProductionButtonListener()),
	RESEARCH_BUTTON("BTN_ENERGYMENUE", new SystemViewButtonListeners.EnergyButtonListener()),
	INTELLIGENCE_BUTTON("BTN_BUILDING_OVERVIEWMENUE", new SystemViewButtonListeners.StructuresButtonListener()),
	DIPLOMACY_BUTTON("BTN_TRADEMENUE", new SystemViewButtonListeners.TradeButtonListener());

	private String label;
	private ClickListener listener;
	SystemViewButtonType(String label, ClickListener listener) {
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