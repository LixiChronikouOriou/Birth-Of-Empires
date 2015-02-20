package com.lastquestionsoft.lastquestion.races;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.RaceProperty;
import com.lastquestionsoft.lastquestion.general.StringDB;

public class GenDiploMessage {
	/**
	 * Generates an offer text for a minor race
	 * @param manager
	 * @param info
	 * @return
	 */
	public static DiplomacyInfo generateMinorOffer(ResourceManager manager, DiplomacyInfo info) {
		Race race = manager.getRaceController().getRace(info.fromRace); 
		Array<String> searchText = new Array<String>();
		if(race.isRaceProperty(RaceProperty.FINANCIAL))
			searchText.add("FINANCIAL:");
		if(race.isRaceProperty(RaceProperty.WARLIKE))
			searchText.add("WARLIKE:");
		if(race.isRaceProperty(RaceProperty.AGRARIAN))
			searchText.add("FARMER:");
		if(race.isRaceProperty(RaceProperty.INDUSTRIAL))
			searchText.add("INDUSTRIAL:");
		if(race.isRaceProperty(RaceProperty.SECRET))
			searchText.add("SECRET:");
		if(race.isRaceProperty(RaceProperty.SCIENTIFIC))
			searchText.add("RESEARCHER:");
		if(race.isRaceProperty(RaceProperty.PRODUCER))
			searchText.add("PRODUCER:");
		if(race.isRaceProperty(RaceProperty.PACIFIST))
			searchText.add("PACIFIST:");
		if(race.isRaceProperty(RaceProperty.SNEAKY))
			searchText.add("SNEAKY:");
		if(race.isRaceProperty(RaceProperty.SOLOING))
			searchText.add("SOLOING:");
		if(race.isRaceProperty(RaceProperty.HOSTILE))
			searchText.add("HOSTILE:");
		if(searchText.size == 0)
			searchText.add("NOTHING_SPECIAL:");
		FileHandle handle = Gdx.files.internal("data/races/minorsdiplooffers.txt");		

		String search = String.format("%s:", info.fromRace);
		search = search.toUpperCase();
		String search2 = searchText.get((int)(Math.random() * searchText.size));

		int infoCount = 6;
		String read[] = new String[infoCount];
		String content = handle.readString();
		String[] input = content.split("\n");
		if(input.length != 0) {
			int startPos = 0;
			while(startPos < input.length) {
				String line = input[startPos++].trim();
				if(line.equals(search) || line.equals(search2)) {
					for(int i = 0; i < infoCount; i++) {
						read[i] = input[startPos++].trim();						
					}
					break;
				}
			}
		}

		String offerText = "";
		String headLine = "";
		switch(info.type) {
			case TRADE:
				headLine = StringDB.getString("TRADE_AGREEMENT_OFFER");
				offerText = read[0];
				break;
			case FRIENDSHIP:
				headLine = StringDB.getString("FRIENDSHIP_OFFER");
				offerText = read[1];
				break;
			case COOPERATION:
				headLine = StringDB.getString("COOPERATION_OFFER");
				offerText = read[2];
				break;
			case ALLIANCE:
				headLine = StringDB.getString("ALLIANCE_OFFER");
				offerText = read[3];
				break;
			case MEMBERSHIP:
				headLine = StringDB.getString("MEMBERSHIP_OFFER");
				offerText = read[4];
				break;
			case WAR:
				headLine = StringDB.getString("WAR_OFFER");
				offerText = read[0];
				break;
			default:
				break;
		}
		info.headLine = headLine;
		info.text = offerText;
		return info;
	}
}
