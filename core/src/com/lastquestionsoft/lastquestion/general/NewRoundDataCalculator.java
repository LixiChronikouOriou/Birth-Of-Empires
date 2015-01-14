package com.lastquestionsoft.lastquestion.general;

import java.util.Iterator;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.ViewTypes;
import com.lastquestionsoft.lastquestion.general.EmpireNews.EmpireNewsType;
import com.lastquestionsoft.lastquestion.races.Empire;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.starsystem.SystemProd;
import com.lastquestionsoft.lastquestion.troops.TroopInfo;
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
	private void emitLostRouteMEssage(int deletedRoutes, String singleKey, String multiKey, String sectorname, IntPoint coord, Empire empire) {
		String news;
		if(deletedRoutes == 1)
			news = StringDB.getString(singleKey, false, sectorname);
		else {
			String lost = String.format("%d", deletedRoutes);
			news = StringDB.getString(multiKey, false, lost, sectorname);
		}
		EmpireNews message = new EmpireNews();
		message.CreateNews(news, EmpireNewsType.ECONOMY, "", coord, false, 4);
		empire.addMsg(message);
	}
	//Function checks, whether trade and resource routes starting in this system are still valid.
    //If not, removes them and queues messages about that.
	public void checkRoutes(StarSystem system, Major major) {
		Empire empire = major.getEmpire();
		IntPoint coord = system.getCoordinates();
		String sectorname = system.getName();
		boolean selectEmpireScreen = false;
		int deletedTradeRoutes = 0;
		deletedTradeRoutes += system.checkTradeRoutesDiplomacy();
		deletedTradeRoutes += system.checkTradeRoutes(empire.getResearch().getResearchInfo());
		if(deletedTradeRoutes > 0) {
			selectEmpireScreen = true;
			emitLostRouteMEssage(deletedTradeRoutes, "LOST_ONE_TRADEROUTE", "LOST_TRADEROUTES", sectorname, coord, empire);
		}
		int deletedResourceRoutes = 0;
		deletedResourceRoutes += system.checkResourceRoutesExistence();
		deletedResourceRoutes += system.checkResourceRoutes(empire.getResearch().getResearchInfo());
		if(deletedResourceRoutes > 0) {
			selectEmpireScreen = true;
			emitLostRouteMEssage(deletedResourceRoutes, "LOST_ONE_RESOURCEROUTE", "LOST_RESOURCEROUTES", sectorname, coord, empire);
		}

		if(selectEmpireScreen)
			res.getUniverseMap().setNextActiveView(ViewTypes.EMPIRE_VIEW, major);
	}
	//TODO: calcIntelligenceBoni
	public void calcMorale(StarSystem system, Array<TroopInfo> troopInfo) {
		//if the system was conquered the morale is reduced each round a bit
		if(system.isTaken() && system.getMorale() > 70)
			system.setMorale(-((int)(Math.random()*2)));
		system.includeTroopMoraleValue(troopInfo);
	}
	//TODO: CalcExtraVisibilityAndRangeDueToDiplomacy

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
