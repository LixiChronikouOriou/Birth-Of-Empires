package com.lastquestionsoft.lastquestion.races;

import java.util.HashSet;

import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.RaceProperty;
import com.lastquestionsoft.lastquestion.ships.ShipHistory;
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
	public int Create(String[] info, int pos) {
		raceID = info[pos++];
		homeSystem = info[pos++];
		name = info[pos++];
		nameArticle = info[pos++];

		empireName = info[pos++];
		empireWithArticle = info[pos++] + " " + empireName;
		empireWithAssignedArticle = info[pos++] + " " + empireName;
		prefix = info[pos++];

		description = info[pos++];
		buildingNumber = Integer.parseInt(info[pos++]);
		shipNumber = Integer.parseInt(info[pos++]);
		moralNumber = Integer.parseInt(info[pos++]);

		String raceProperties = info[pos++];
		String[] racePropertyArray = raceProperties.split(",");
		for(int i = 0; i < racePropertyArray.length; i++) {
			RaceProperty prop = RaceProperty.NOTHING_SPECIAL;
			prop.setType(Integer.parseInt(racePropertyArray[i]));
			setRaceProperty(prop, true);
		}
		String raceAbilities = info[pos++];
		String[] raceAbilityArray = raceAbilities.split(",");
		for(int i = 0; i < raceAbilityArray.length; i++) {
			int ability = Integer.parseInt(raceAbilityArray[i]);
			setSpecialAbility(ability, true);
		}

		diplomacyBonus = Integer.parseInt(info[pos++]);
		graphicFile = info[pos++];
		raceDesign.clrSector = RaceDesign.stringToColor(info[pos++]);
		raceDesign.clrSmallBtn = RaceDesign.stringToColor(info[pos++]);
		raceDesign.clrLargeBtn = RaceDesign.stringToColor(info[pos++]);
		raceDesign.clrSmallText = RaceDesign.stringToColor(info[pos++]);
		raceDesign.clrNormalText = RaceDesign.stringToColor(info[pos++]);
		raceDesign.clrSecondText = RaceDesign.stringToColor(info[pos++]);

		raceDesign.clrGalaxySectorText = RaceDesign.stringToColor(info[pos++]);

		raceDesign.clrListMarkTextColor = RaceDesign.stringToColor(info[pos++]);
		raceDesign.clrListMarkPenColor = RaceDesign.stringToColor(info[pos++]);
		raceDesign.clrRouteColor = RaceDesign.stringToColor(info[pos++]);

		pos += 2; // font size shouldn't be important for us

		raceDesign.fontName = info[pos++];

		player = false;
		float fTax = 1.15f;
		if(isRaceProperty(RaceProperty.FINANCIAL))
			fTax = Math.min(fTax, 1.05f);
		trade.setTax(fTax);
		// empire.setEmpireID(raceID)

		return pos;
	}


}
