package com.lastquestionsoft.lastquestion.galaxy;

import com.lastquestionsoft.lastquestion.constants.StarType;
import com.lastquestionsoft.lastquestion.general.InGameEntity;

public class Star extends InGameEntity {
	StarType starType;

	public Star(StarType type, String name) {
		this.name = name;
		this.starType = type;
	}
	public StarType getStarType() {
		return starType;
	}
}
