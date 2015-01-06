package com.lastquestionsoft.lastquestion.constants;

import com.lastquestionsoft.lastquestion.galaxy.UniverseRenderer;
import com.lastquestionsoft.lastquestion.ui.screens.DiplomacyScreen;
import com.lastquestionsoft.lastquestion.ui.screens.EmpireScreen;
import com.lastquestionsoft.lastquestion.ui.screens.IntelScreen;
import com.lastquestionsoft.lastquestion.ui.screens.OptionsScreen;
import com.lastquestionsoft.lastquestion.ui.screens.ResearchScreen;
import com.lastquestionsoft.lastquestion.ui.screens.SystemBuildScreen;
import com.lastquestionsoft.lastquestion.ui.screens.TradeScreen;

public enum ViewTypes {
	GALAXY_VIEW(UniverseRenderer.class),
	SYSTEM_VIEW(SystemBuildScreen.class),
	RESEARCH_VIEW(ResearchScreen.class),
	INTEL_VIEW(IntelScreen.class),
	DIPLOMACY_VIEW(DiplomacyScreen.class),
	TRADE_VIEW(TradeScreen.class),
	EMPIRE_VIEW(EmpireScreen.class),
	FLEET_VIEW(null), //TODO: add this
	SHIPDESIGN_VIEW(SystemBuildScreen.class),
	TRANSPORT_VIEW(null),
	EVENT_VIEW(EmpireScreen.class),
	COMBAT_VIEW(null),
	OPTIONS_VIEW(OptionsScreen.class);

	private Class<?> classType;

	private ViewTypes(Class<?> classType) {
		this.classType = classType;
	}
	public Class<?> getClassType() {
		return classType;
	}
}
