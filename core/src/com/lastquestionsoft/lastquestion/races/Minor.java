package com.lastquestionsoft.lastquestion.races;

import java.util.Iterator;

import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.CombatTactics;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
import com.lastquestionsoft.lastquestion.constants.PlayerRaces;
import com.lastquestionsoft.lastquestion.constants.RaceProperty;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class Minor extends Race {
	// read from file
	private int technologicalProgress;
	private int corruptibility;
	private boolean spaceFlight;

	private boolean subjugated;
	ObjectMap<String, Integer> acceptance;

	public enum RaceModType {
		RACE_MOD_TYPE_FOOD,
		RACE_MOD_TYPE_INDUSTRY,
		RACE_MOD_TYPE_ENERGY,
		RACE_MOD_TYPE_SECURITY,
		RACE_MOD_TYPE_RESEARCH,
		RACE_MOD_TYPE_ALL_RESOURCES,
		RACE_MOD_TYPE_CREDITS
	}
	public Minor() {
		this(null);
	}
	public Minor(ResourceManager res) {
		super(RaceType.RACE_TYPE_MINOR, res);
		acceptance = new ObjectMap<String, Integer>();
		technologicalProgress = 0;
		corruptibility = 0;
		spaceFlight = false;
		subjugated = false;
	}
	@Override
	public int create(String[] info, int pos) {
		raceID = info[pos++].trim().replaceFirst(":", "");
		homeSystem = raceID.toLowerCase();
		String firstLetter = homeSystem.substring(0, 1);
		homeSystem = homeSystem.replaceFirst(firstLetter, firstLetter.toUpperCase());
		name = info[pos++].trim();
		description = info[pos++].trim();
		graphicFile = info[pos++].trim();
		pos += 6;
		technologicalProgress = Integer.parseInt(info[pos++].trim());
		String raceProperties = info[pos++].trim();
		String[] racePropertyArray = raceProperties.split(",");
		for(int i = 0; i < racePropertyArray.length; i++) {
			RaceProperty prop = RaceProperty.NOTHING_SPECIAL;
			prop.setType(Integer.parseInt(racePropertyArray[i].trim()));
			setRaceProperty(prop, true);
		}

		spaceFlight = Integer.parseInt(info[pos++].trim()) == 0 ? false : true;
		corruptibility = Integer.parseInt(info[pos++].trim());
		shipNumber = PlayerRaces.MINORNUMBER.getType();
		//TODO: AI
		return pos;
	}
	public int getTechnologicalProgress() {
		return technologicalProgress;
	}
	public int getCorruptibility() {
		return corruptibility;
	}
	public boolean getSpaceFlightNation() {
		return spaceFlight;
	}
	public boolean isSubjugated() {
		return subjugated;
	}
	public int getAcceptancePoints(String raceId) {
		return acceptance.get(raceId, 0);
	}
	//TODO: tooltip?
	public void setTechnologicalProgress(int technologicalProgress) {
		this.technologicalProgress = technologicalProgress;
	}
	public void setCorruptibility(int corruptibility) {
		this.corruptibility = corruptibility;
	}
	public void setSpaceFlight() {
		setSpaceFlight(true);
	}
	public void setSpaceFlight(boolean spaceFlight) {
		this.spaceFlight = spaceFlight;
	}
	public void setAcceptancePoints(String raceID, int add) {
		if(add == 0)
			return;
		int tmpAcceptance = acceptance.get(raceID, 0) + add;
		tmpAcceptance = Math.min(5000,tmpAcceptance);
		tmpAcceptance = Math.max(0, tmpAcceptance);
		if(tmpAcceptance == 0)
			acceptance.remove(raceID);
		else
			acceptance.put(raceID, tmpAcceptance);
	}
	public void setSubjugated(boolean subjugated) {
		this.subjugated = subjugated;
	}
	/**
	 * This function lets a minor race to colonize a planet in its home system with a degree of probability
	 * @return
	 */
	public boolean perhapsExtend() {
		StarSystem system = resourceManager.getUniverseMap().getStarSystemAt(coordinates);
		if(!system.getOwnerId().equals(raceID))
			return false;
		boolean colonized = system.perhapsMinorExtends(technologicalProgress);
		if(colonized)
			system.setInhabitants(system.getCurrentInhabitants());
		return colonized;
	}
	/**
	 * This function decides if a minor race can build a ship or not
	 */
	public void perhapsBuildShip() {
		if(!spaceFlight)
			return;
		if(coordinates.equals(new IntPoint()))
			return;

		StarSystem system = resourceManager.getUniverseMap().getStarSystemAt(coordinates);
		if(!system.getOwnerId().equals(raceID))
			return;
		for(int i = 0; i < resourceManager.getShipInfos().size; i++) {
			ShipInfo shipInfo = resourceManager.getShipInfos().get(i);
			if(shipInfo.getRace() == PlayerRaces.MINORNUMBER.getType()) {
				int avgTechLevel = resourceManager.getStatistics().getAverageTechLevel();
				int techLevel = avgTechLevel + technologicalProgress / 2;

				int[] researchLevels = {techLevel, techLevel, techLevel, techLevel, techLevel, techLevel};
				if(shipInfo.isThisShipBuildableNow(researchLevels)) {
					//calculate probability
					int number = 1;
					for(int j = 0; j < resourceManager.getUniverseMap().getShipMap().getSize(); j++) {
						Ships ship = resourceManager.getUniverseMap().getShipMap().getAt(i);
						if(ship.getOwnerId().equals(getOwnerId()) && ship.getShipClass().equals(shipInfo.getShipClass()))
							number++;
					}
					number *= 5;
					int rnd = (int)(Math.random()*number);
					if(rnd == 0) {
						Ships ship = resourceManager.getUniverseMap().buildShip(shipInfo.getID(), getCoordinates(), getOwnerId());
						//for non-agressive races set to AVOID
						if(!isRaceProperty(RaceProperty.HOSTILE)
							&& !isRaceProperty(RaceProperty.WARLIKE)
							&& !isRaceProperty(RaceProperty.SNEAKY)
							&& !isRaceProperty(RaceProperty.SECRET)) {
							ship.unsetCurrentOrder();
							ship.setCombatTactics(CombatTactics.CT_AVOID);
						}
						return;
					}
				}
			}
		}
	}

	//TODO: from calcAcceptancePoints
	//

	public boolean isMemberTo() {
		return isMemberTo("");
	}
	public boolean isMemberTo(String majorID) {
		if(!majorID.equals(""))
			return getAgreement(majorID) == DiplomaticAgreement.MEMBERSHIP;
		for(Iterator<Entry<String, DiplomaticAgreement>> iter = agreements.entries().iterator(); iter.hasNext();) {
			Entry<String, DiplomaticAgreement> e = iter.next();
			if(e.value == DiplomaticAgreement.MEMBERSHIP)
				return true;
		}
		return false;
	}
	public double getRaceMod(RaceModType type) {
		double bonus = 0;
		switch(type) {
			case RACE_MOD_TYPE_FOOD:
				if(isRaceProperty(RaceProperty.AGRARIAN))
					bonus += 25;
				if(isRaceProperty(RaceProperty.PACIFIST))
					bonus += 15;
				break;
			case RACE_MOD_TYPE_INDUSTRY:
				if(isRaceProperty(RaceProperty.WARLIKE) || isRaceProperty(RaceProperty.HOSTILE))
					bonus += 15;
				if(isRaceProperty(RaceProperty.INDUSTRIAL))
					bonus += 25;
				if(isRaceProperty(RaceProperty.SNEAKY))
					bonus += 10;
				break;
			case RACE_MOD_TYPE_ENERGY:
				if(isRaceProperty(RaceProperty.WARLIKE) || isRaceProperty(RaceProperty.HOSTILE))
					bonus += 10;
				break;
			case RACE_MOD_TYPE_SECURITY:
				if(isRaceProperty(RaceProperty.SECRET))
					bonus += 25;
				if(isRaceProperty(RaceProperty.SNEAKY))
					bonus += 15;
				break;
			case RACE_MOD_TYPE_RESEARCH:
				if(isRaceProperty(RaceProperty.SCIENTIFIC))
					bonus += 25;
				if(isRaceProperty(RaceProperty.PACIFIST))
					bonus += 10;
				break;
			case RACE_MOD_TYPE_ALL_RESOURCES:
				if(isRaceProperty(RaceProperty.PRODUCER))
					bonus += 10;
				break;
			case RACE_MOD_TYPE_CREDITS:
				if(isRaceProperty(RaceProperty.FINANCIAL))
					bonus += 25;
				break;
		}
		return bonus;
	}
}
