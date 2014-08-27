package com.lastquestionsoft.lastquestion.races;

import java.util.HashSet;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.RaceProperty;
import com.lastquestionsoft.lastquestion.constants.ShipRange;
import com.lastquestionsoft.lastquestion.constants.ShipType;
import com.lastquestionsoft.lastquestion.ships.ShipHistory;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;
import com.lastquestionsoft.lastquestion.trade.Trade;

public class Major extends Race {
	private boolean player; 							///< is the race played by a human?
	private String empireName;							///< longer empire name
	private String empireWithArticle;					///< article of empire name
	private String empireWithAssignedArticle;			///< assigned article for the empire name
	private String prefix;								///< race prefix

	private int diplomacyBonus;							///< bonus for diplomatic treaties, 0 == no bonus/malus

	private ObjectMap<String, Integer> agrDuration;		///< remaining turns of an agreement, (0 == unlimited)
	private HashSet<String> defencePact;				///< does the race have a defence pact with an another race
	private ObjectMap<String, Integer> defDuration;		///< saves the duration of the defence pacts

	private RaceDesign raceDesign;						///< holds the information about racial colors, fonts etc

	private Empire empire;								///< the empire of the main race
	private Trade trade;								///< trade info for this race
	private ShipHistory shipHistory;					///< statistic data about the ships of this race
	private StarMap starMap;

	//TODO: observers
	public Major() {
		this(null);
	}
	public Major(ResourceManager res) {
		super(RaceType.RACE_TYPE_MAJOR, res);
		player = false;
		empireName = "";
		empireWithArticle = "";
		empireWithAssignedArticle = "";
		prefix = "";
		diplomacyBonus = 0;

		agrDuration = new ObjectMap<String, Integer>();
		defencePact = new HashSet<String>();
		defDuration = new ObjectMap<String, Integer>();

		raceDesign = new RaceDesign();
		empire = new Empire();
		trade = new Trade();
		shipHistory = new ShipHistory();
		starMap = null;
	}
    @Override
	public void read(Kryo kryo, Input input) {
    	super.read(kryo, input);
    	//TODO: add fields to read
    }
    @Override
	public void write(Kryo kryo, Output output) {
    	super.write(kryo, output);
    	//TODO: add fields to write
    }
    public void updateRace(Major m) {
    	super.updateRace(m);
    	agrDuration = m.agrDuration;
    	defencePact = m.defencePact;
    	defDuration = m.defDuration;
    	empire = m.empire;
    	trade = m.trade;
    	shipHistory = m.shipHistory;
    	starMap = m.starMap;
    }
	@Override
	public int Create(String[] info, int pos) {
		raceID = info[pos++].trim();
		homeSystem = info[pos++].trim();
		name = info[pos++].trim();
		nameArticle = info[pos++].trim();

		empireName = info[pos++].trim();
		empireWithArticle = info[pos++].trim() + " " + empireName;
		empireWithAssignedArticle = info[pos++].trim() + " " + empireName;
		prefix = info[pos++].trim();

		description = info[pos++].trim();
		buildingNumber = Integer.parseInt(info[pos++].trim());
		shipNumber = Integer.parseInt(info[pos++].trim());
		moralNumber = Integer.parseInt(info[pos++].trim());

		String raceProperties = info[pos++].trim();
		String[] racePropertyArray = raceProperties.split(",");
		for(int i = 0; i < racePropertyArray.length; i++) {
			RaceProperty prop = RaceProperty.NOTHING_SPECIAL;
			prop.setType(Integer.parseInt(racePropertyArray[i].trim()));
			setRaceProperty(prop, true);
		}
		String raceAbilities = info[pos++].trim();
		String[] raceAbilityArray = raceAbilities.split(",");
		for(int i = 0; i < raceAbilityArray.length; i++) {
			int ability = Integer.parseInt(raceAbilityArray[i].trim());
			setSpecialAbility(ability, true);
		}

		diplomacyBonus = Integer.parseInt(info[pos++].trim());
		graphicFile = info[pos++].trim();
		raceDesign.clrSector = RaceDesign.stringToColor(info[pos++].trim());
		raceDesign.clrSmallBtn = RaceDesign.stringToColor(info[pos++].trim());
		raceDesign.clrLargeBtn = RaceDesign.stringToColor(info[pos++].trim());
		raceDesign.clrSmallText = RaceDesign.stringToColor(info[pos++].trim());
		raceDesign.clrNormalText = RaceDesign.stringToColor(info[pos++].trim());
		raceDesign.clrSecondText = RaceDesign.stringToColor(info[pos++].trim());

		raceDesign.clrGalaxySectorText = RaceDesign.stringToColor(info[pos++].trim());

		raceDesign.clrListMarkTextColor = RaceDesign.stringToColor(info[pos++].trim());
		raceDesign.clrListMarkPenColor = RaceDesign.stringToColor(info[pos++].trim());
		raceDesign.clrRouteColor = RaceDesign.stringToColor(info[pos++].trim());

		pos += 2; // font size shouldn't be important for us

		raceDesign.fontName = info[pos++].trim();

		player = false;
		float fTax = 1.15f;
		if(isRaceProperty(RaceProperty.FINANCIAL))
			fTax = Math.min(fTax, 1.05f);
		trade.setTax(fTax);
		trade.getTradeHistory().saveCurrentPrices(trade.getResourcePrice(), trade.getTax());

		empire.setEmpireID(raceID);

		//TODO: ai
		return pos;
	}
	@Override
	public Empire getEmpire() {
		return empire;
	}
	public RaceDesign getRaceDesign() {
		return raceDesign;
	}
	public Trade getTrade() {
		return trade;
	}
	public ShipHistory getShipHistory() {
		return shipHistory;
	}
	public StarMap getStarMap() {
		return starMap;
	}
	public void createStarMap() {
		starMap = new StarMap(!player, 3 - ShipRange.MIDDLE.getRange());
	}
	public String getEmpireName() {
		return empireName;
	}
	public String getEmpireNameWithArticle() {
		return empireWithArticle;
	}
	public String getEmpireNameWithAssignedArticle() {
		return empireWithAssignedArticle;
	}
	public String getPrefix() {
		return prefix;
	}
	public boolean isHumanPlayer() {
		return player;
	}
	/**
	 * in addition to that this major belongs to a human player, consider whether autoturns is active
	 * @return if false, the ai plays
	 */
	public boolean aHumanPlays() {
		if(!isHumanPlayer())
			return false;
		return resourceManager.getCurrentRound() > GamePreferences.autoTurns;
	}
	public boolean canBuildShip(ShipType type, int[] researchLevel, ShipInfo info) {
		return info.getRace() == getRaceShipNumber()
				&& info.getShipType() == type && info.isThisShipBuildableNow(researchLevel);
	}
	public int bestBuildableVariant(ShipType type, Array<ShipInfo> shipInfoArray) {
		int id = -1;
		int costs = 0;
		Research rs = empire.getResearch();
		int[] researchLevels = { rs.getBioTech(),
								 rs.getEnergyTech(),
								 rs.getComputerTech(),
								 rs.getPropulsionTech(),
								 rs.getConstructionTech(),
								 rs.getWeaponTech() };
		for(int i = 0; i < shipInfoArray.size; i++) {
			ShipInfo info = shipInfoArray.get(i);
			if(canBuildShip(type, researchLevels, info) && info.getBaseIndustry() > costs) {
				costs = info.getBaseIndustry();
				id = info.getID();
			}
		}
		return id;
	}
	public void setHumanPlayer(boolean is) {
		player = is;
	}
	public int getDiplomacyBonus() {
		return diplomacyBonus;
	}
	//TODO: agreement stuff
}
