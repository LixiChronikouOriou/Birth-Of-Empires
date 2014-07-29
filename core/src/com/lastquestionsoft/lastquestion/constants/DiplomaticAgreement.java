package com.lastquestionsoft.lastquestion.constants;

public enum DiplomaticAgreement {
	WARPACT(-5),	// if partner agrees common war declaration
	DEFENCEPACT(-2),// it can be offered except in alliance or war
	WAR(-1),		// declaration of war
	NONE(0),
	NAP(1),
	TRADE(2),		// trade possible with resources etc.
	FRIENDSHIP(3),	// diplomatic agreements with other races become visible
	COOPERATION(4),	// shipyards and outposts can be used
	ALLIANCE(5),	// cooperation on a diplomatic level
	MEMBERSHIP(6),
	PRESENT(10),
	CORRUPTION(11),
	REQUEST(12);

	int type;
	private DiplomaticAgreement(int type) {
		this.type = type;
	}
	public int getType() {
		return type;
	}
}
