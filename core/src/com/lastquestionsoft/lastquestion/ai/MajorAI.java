package com.lastquestionsoft.lastquestion.ai;

import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.AnswerStatus;
import com.lastquestionsoft.lastquestion.races.DiplomacyInfo;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.utils.Pair;

public class MajorAI extends DiplomacyAI {

	public MajorAI(ResourceManager manager, Race race) {
		super(manager, race);
	}
	@Override
	public AnswerStatus reactOnOffer(DiplomacyInfo info) {
		return AnswerStatus.DECLINED;//TODO:
	}
	@Override
	public DiplomacyInfo makeOffer(String otherRaceID) {
		return null; //TODO:
	}
	@Override
	protected void reactOnDowry(DiplomacyInfo info) {
		//TODO:
	}
}
