package com.lastquestionsoft.lastquestion.ui.systemview;


public enum SystemViewButtonType {
	BUILD_LIST_BUTTON("BTN_BUILDMENUE", "buildmenu"),
	PRODUCTION_BUTTON("BTN_WORKERSMENUE", "workmenu"),
	ENERGY_BUTTON("BTN_ENERGYMENUE", "energymenu"),
	BUILDING_OVERVIEW_BUTTON("BTN_BUILDING_OVERVIEWMENUE", "overviewmenu"),
	TRADE_BUTTON("BTN_TRADEMENUE", "systrademenu");

	private String label;
	private String bgImage;
	SystemViewButtonType(String label, String bgImage) {
		this.label = label;
		this.bgImage = bgImage;
	}
	public String getLabel() {
		return label;
	}
	public String getBgImage() {
		return bgImage;
	}
}