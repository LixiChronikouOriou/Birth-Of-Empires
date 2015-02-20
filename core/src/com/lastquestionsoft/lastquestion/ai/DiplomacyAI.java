package com.lastquestionsoft.lastquestion.ai;

import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.AnswerStatus;
import com.lastquestionsoft.lastquestion.races.DiplomacyInfo;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.utils.Pair;

public abstract class DiplomacyAI {
	protected Race race; //the race to which this object belongs to
	protected ResourceManager manager;

	public DiplomacyAI(ResourceManager manager, Race race) {
		this.manager = manager;
		this.race = race;
	}
	/**
	 * This function calculates how an AI controlled race reacts on an offer
	 * @param info - the info of the offer
	 * @return - Accepted/Declined or Not_Reacted
	 */
	public abstract AnswerStatus reactOnOffer(DiplomacyInfo info);
	/**
	 * Function which creates a diplomatic message
	 * @param raceID - id of the race to whom it makes the offer
	 * @return - null if no offer was made, otherwise a diplomacyInfo instance
	 */
	public abstract DiplomacyInfo makeOffer(String otherRaceID);
	/**
	 * Function calculates the improvement of the relationship if credits or resources were transferred
	 * The credits are not transferred here effectively, but the relation is improved 
	 * @param info - reference on a diplomatic info
	 */
	protected abstract void reactOnDowry(DiplomacyInfo info);
}
