package com.lastquestionsoft.lastquestion.constants;

import com.lastquestionsoft.lastquestion.events.EventScreen;
import com.lastquestionsoft.lastquestion.ui.mainmenu.MainMenu;
import com.lastquestionsoft.lastquestion.ui.screens.CombatScreen;
import com.lastquestionsoft.lastquestion.ui.screens.DiplomacyScreen;
import com.lastquestionsoft.lastquestion.ui.screens.EmpireScreen;
import com.lastquestionsoft.lastquestion.ui.screens.FleetScreen;
import com.lastquestionsoft.lastquestion.ui.screens.IntelScreen;
import com.lastquestionsoft.lastquestion.ui.screens.OptionsScreen;
import com.lastquestionsoft.lastquestion.ui.screens.ResearchScreen;
import com.lastquestionsoft.lastquestion.ui.screens.ShipDesignScreen;
import com.lastquestionsoft.lastquestion.ui.screens.SystemBuildScreen;
import com.lastquestionsoft.lastquestion.ui.screens.TradeScreen;
import com.lastquestionsoft.lastquestion.ui.screens.TransportScreen;
import com.lastquestionsoft.lastquestion.ui.screens.UniverseRenderer;

public enum ViewTypes {
	NULL_VIEW(null),
	GALAXY_VIEW(UniverseRenderer.class),
	SYSTEM_VIEW(SystemBuildScreen.class),
	RESEARCH_VIEW(ResearchScreen.class),
	INTEL_VIEW(IntelScreen.class),
	DIPLOMACY_VIEW(DiplomacyScreen.class),
	TRADE_VIEW(TradeScreen.class),
	EMPIRE_VIEW(EmpireScreen.class),
	FLEET_VIEW(FleetScreen.class),
	SHIPDESIGN_VIEW(ShipDesignScreen.class),
	TRANSPORT_VIEW(TransportScreen.class),
	EVENT_VIEW(EventScreen.class),
	COMBAT_VIEW(CombatScreen.class),
	OPTIONS_VIEW(OptionsScreen.class),
	MAIN_MENU(MainMenu.class);

	private Class<?> classType;

	private ViewTypes(Class<?> classType) {
		this.classType = classType;
	}
	public Class<?> getClassType() {
		return classType;
	}
}
