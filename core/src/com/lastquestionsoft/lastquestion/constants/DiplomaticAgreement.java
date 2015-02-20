package com.lastquestionsoft.lastquestion.constants;

public enum DiplomaticAgreement {
	WARPACT(-5, ""),	// if partner agrees common war declaration
	DEFENCEPACT(-2, ""),// it can be offered except in alliance or war
	WAR(-1, ""),		// declaration of war
	NONE(0, ""),
	NAP(1, ""),
	TRADE(2, "TRADE_AGREEMENT"),		// trade possible with resources etc.
	FRIENDSHIP(3, "FRIENDSHIP"),	// diplomatic agreements with other races become visible
	COOPERATION(4, "COOPERATION"),	// shipyards and outposts can be used
	ALLIANCE(5, "ALLIANCE"),	// cooperation on a diplomatic level
	MEMBERSHIP(6, "MEMBERSHIP"),
	PRESENT(10, ""),
	CORRUPTION(11, ""),
	REQUEST(12, "");

	private int type;
	private String dbName;
	private DiplomaticAgreement(int type, String name) {
		this.type = type;
		this.dbName = name;
	}
	public int getType() {
		return type;
	}
	public String getdbName() {
		return dbName;
	}
}
