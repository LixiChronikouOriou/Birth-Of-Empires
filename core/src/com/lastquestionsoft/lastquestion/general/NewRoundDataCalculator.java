package com.lastquestionsoft.lastquestion.general;

import java.util.Iterator;

import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.races.Empire;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.starsystem.SystemProd;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class NewRoundDataCalculator {
	private ResourceManager res;
	public NewRoundDataCalculator(ScreenManager res) {
		this.res = res;
	}
	public static void getIntelligenceBoniFromSpecialTechsAndSetThem(ArrayMap<String, Major> majors) {
		for(Iterator<Entry<String, Major>> iter = majors.entries().iterator(); iter.hasNext(); ){
			Entry<String, Major> e = iter.next();
			//TODO: intelligence is not implemented yet
		}
	}
	//Function checks, whether trade and resource routes starting in this system are still valid.
    //If not, removes them and queues messages about that.
	public void checkRoutes(StarSystem system, Major major) {
		Empire empire = major.getEmpire();
		IntPoint coord = system.getCoordinates();
		String sectorName = system.getName();
		boolean selectEmpireScreen = false;
		int deletedTradeRoutes = 0;
		deletedTradeRoutes += system.checkTradeRoutesDiplomacy();
		deletedTradeRoutes += system.checkTradeRoutes(empire.getResearch().getResearchInfo());
		if(deletedTradeRoutes > 0) {
			selectEmpireScreen = true;
			//TODO: emitLostRouteMessage()
		}
		int deletedResourceRoutes = 0;
		deletedResourceRoutes += system.checkResourceRoutesExistence();
		deletedResourceRoutes += system.checkResourceRoutes(empire.getResearch().getResearchInfo());
		if(deletedResourceRoutes > 0) {
			selectEmpireScreen = true;
			//TODO: emitLostRouteMessage()
		}

		//TODO: if(selectEmpireScreen)
		//res.setScreen(screen)
	}
	//TODO:....

    //Function calculates possible effects from sectors or systems which are iterated upon later
    //onto earlier sectors or systems. Such as moral empire wide, which influences
    //all systems starting from (0,0).
    //These effects have effects onto other things which are calculated later,
    //the second time it is iterated over all sectors/systems (after CalcPreLoop())
	public void calcPreLoop() {
		//reset morale
		for(Iterator<Entry<String, Major>> iter = res.getRaceController().getMajors().entries().iterator(); iter.hasNext(); ){
			Entry<String, Major> e = iter.next();
			e.value.getEmpire().setMoraleEmpireWide(0);
		}
		//calc new values
		for(int i = 0; i < res.getUniverseMap().getStarSystems().size; i++) {
			StarSystem system = res.getUniverseMap().getStarSystems().get(i);
			if(system.isSunSystem()) {
				boolean systemOnwerExists = system.isMajorized();
				if(systemOnwerExists) {
					system.calculateEmpireWideMoraleProd(res.getBuildingInfos());
				}
				if(systemOnwerExists || (system.getMinorRace() != null)) {
					Race owner = system.getOwner();
					SystemProd production = system.getProduction();
					int scanPower = production.getScanPower();
					if(scanPower > 0)
						system.putScannedSquare(production.getScanRange(), scanPower, owner);
				}
			}
		}
	}
}
