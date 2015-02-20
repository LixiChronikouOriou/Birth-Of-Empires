package com.lastquestionsoft.lastquestion.races;

import com.badlogic.gdx.utils.ArrayMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.DiplomacyInfoType;

public class DiplomacyController {
	/**
	 * Function which sends diplomatic messages
	 * @param manager
	 */
	public static void send(ResourceManager manager) {
		ArrayMap<String, Race> races = manager.getRaceController().getRaces();
		for(int r = 0; r < races.size; r++)
			races.getValueAt(r).makeOffersAI();

		for(int r = 0; r < races.size; r++) {
			Race race = races.getValueAt(r);

			//delete all answers
			for(int i = 0; i < race.getIncomingDiplomacyNews().size; i++) {
				DiplomacyInfo info = race.getIncomingDiplomacyNews().get(i);
				if(info.flag == DiplomacyInfoType.DIPLOMACY_ANSWER.getType())
					race.getIncomingDiplomacyNews().removeIndex(i--);
			}

			//iterate all outgoing news
			for(int i = 0; i < race.getOutgoingDiplomacyNews().size; i++) {
				DiplomacyInfo info = race.getOutgoingDiplomacyNews().get(i);
				if(manager.getRaceController().getRace(info.toRace) != null) {
					Race toRace = manager.getRaceController().getRace(info.toRace);
					if(toRace.isMajor()) {
						//TODO:
					} else if(toRace.isMinor()) {
						//TODO:
					}
				}
			}
			race.getOutgoingDiplomacyNews().clear();
		}
	}
	/**
	 * Function which receives diplomatic messages
	 * @param manger
	 */
	public static void receive(ResourceManager manger) {
		
	}
}
