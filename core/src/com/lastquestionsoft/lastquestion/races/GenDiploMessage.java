package com.lastquestionsoft.lastquestion.races;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.AnswerStatus;
import com.lastquestionsoft.lastquestion.constants.DiplomacyInfoType;
import com.lastquestionsoft.lastquestion.constants.RaceProperty;
import com.lastquestionsoft.lastquestion.general.StringDB;

public class GenDiploMessage {
	private static Array<String> getSearchText(Race race) {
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
		return searchText;
	}
	/**
	 * Generates an offer text for a minor race
	 * @param manager
	 * @param info
	 * @return
	 */
	public static DiplomacyInfo generateMinorOffer(ResourceManager manager, DiplomacyInfo info) {
		Race race = manager.getRaceController().getRace(info.fromRace); 
		Array<String> searchText = getSearchText(race);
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
	public static DiplomacyInfo generateMinorAnswer(ResourceManager manager, DiplomacyInfo info) {
		Race race = manager.getRaceController().getRace(info.fromRace); 
		Array<String> searchText = getSearchText(race);
		FileHandle handle = Gdx.files.internal("data/races/minorsdiploanswers.txt");		
		String search = String.format("%s:", info.toRace);
		search = search.toUpperCase();
		String search2 = searchText.get((int)(Math.random() * searchText.size));

		int infoCount = 13;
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

		String answer = "";
		switch(info.type) {
			case TRADE:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[0];
					info.headLine = StringDB.getString("ACCEPT_TRADE_AGREEMENT");
				} else {
					answer = read[6];
					info.headLine = StringDB.getString("DECLINE_TRADE_AGREEMENT");
				}
				break;
			case FRIENDSHIP:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[1];
					info.headLine = StringDB.getString("ACCEPT_FRIENDSHIP");
				} else {
					answer = read[7];
					info.headLine = StringDB.getString("DECLINE_FRIENDSHIP");
				}
				break;
			case COOPERATION:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[2];
					info.headLine = StringDB.getString("ACCEPT_COOPERATION");
				} else {
					answer = read[8];
					info.headLine = StringDB.getString("DECLINE_COOPERATION");
				}
				break;			
			case ALLIANCE:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[3];
					info.headLine = StringDB.getString("ACCEPT_ALLIANCE");
				} else {
					answer = read[9];
					info.headLine = StringDB.getString("DECLINE_ALLIANCE");
				}
				break;
			case MEMBERSHIP:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[4];
					info.headLine = StringDB.getString("ACCEPT_MEMBERSHIP");
				} else {
					answer = read[10];
					info.headLine = StringDB.getString("DECLINE_MEMBERSHIP");
				}
				break;
			case CORRUPTION:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[5];
					info.headLine = StringDB.getString("ACCEPT_CORRUPTION");
				} else {
					answer = read[11];
					info.headLine = StringDB.getString("DECLINE_CORRUPTION");
				}
				break;
			case WAR:
				answer = read[12];
				info.headLine = StringDB.getString("WAR_OFFER");				
				break;
			default:
				break;
		}

		info.flag = DiplomacyInfoType.DIPLOMACY_ANSWER.getType();
		info.text = answer;
		//switch sender/receiver
		info.toRace = info.fromRace;
		info.fromRace = race.getRaceId();
		return info;
	}
	/**
	 * This function generates an answer on a diplomatic offer to a major race
	 * @param info
	 * @return
	 */
	public static DiplomacyInfo generateMajorAnswer(DiplomacyInfo info) {
		FileHandle handle = Gdx.files.internal("data/races/majorsdiploanswers.txt");		

		String search = String.format("%s:", info.toRace).toUpperCase();
		int infoCount = 17;
		String read[] = new String[infoCount];
		String content = handle.readString();
		String[] input = content.split("\n");
		if(input.length != 0) {
			int startPos = 0;
			while(startPos < input.length) {
				String line = input[startPos++].trim();
				if(line.equals(search)) {
					for(int i = 0; i < infoCount; i++) {
						read[i] = input[startPos++].trim();						
					}
					break;
				}
			}
		}

		String answer = "";
		switch(info.type) {
			case TRADE:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[0];
					info.headLine = StringDB.getString("ACCEPT_TRADE_AGREEMENT");
				} else {
					answer = read[8];
					info.headLine = StringDB.getString("DECLINE_TRADE_AGREEMENT");
				}
				break;
			case FRIENDSHIP:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[1];
					info.headLine = StringDB.getString("ACCEPT_FRIENDSHIP");
				} else {
					answer = read[9];
					info.headLine = StringDB.getString("DECLINE_FRIENDSHIP");
				}
				break;
			case COOPERATION:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[2];
					info.headLine = StringDB.getString("ACCEPT_COOPERATION");
				} else {
					answer = read[10];
					info.headLine = StringDB.getString("DECLINE_COOPERATION");
				}
				break;			
			case ALLIANCE:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[3];
					info.headLine = StringDB.getString("ACCEPT_ALLIANCE");
				} else {
					answer = read[11];
					info.headLine = StringDB.getString("DECLINE_ALLIANCE");
				}
				break;
			case NAP:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[4];
					info.headLine = StringDB.getString("ACCEPT_NON_AGGRESSION");
				} else {
					answer = read[12];
					info.headLine = StringDB.getString("DECLINE_NON_AGGRESSION");
				}
				break;
			case DEFENCEPACT:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[5];
					info.headLine = StringDB.getString("ACCEPT_DEFENCE_PACT");
				} else {
					answer = read[13];
					info.headLine = StringDB.getString("DECLINE_DEFENCE_PACT");
				}
				break;
			case WARPACT:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[6];
					info.headLine = StringDB.getString("ACCEPT_WARPACT");
				} else {
					answer = read[14];
					info.headLine = StringDB.getString("DECLINE_WARPACT");
				}
				break;
			case REQUEST:
				if(info.answerStatus == AnswerStatus.ACCEPTED) {
					answer = read[7];
					info.headLine = StringDB.getString("ACCEPT_REQUEST");
				} else {
					answer = read[15];
					info.headLine = StringDB.getString("DECLINE_REQUEST");
				}
				break;
			case WAR:
				answer = read[16];
				info.headLine = StringDB.getString("WAR_OFFER");				
				break;
			default:
				break;
		}

		info.flag = DiplomacyInfoType.DIPLOMACY_ANSWER.getType();
		info.text = answer;
		//switch from and to
		String oldToRace = info.toRace;
		info.toRace = info.fromRace;
		info.fromRace = oldToRace;
		return info;
	}
}
