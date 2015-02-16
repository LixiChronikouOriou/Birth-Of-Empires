package com.lastquestionsoft.lastquestion.ui.tradeview;

import java.util.HashMap;
import java.util.Map;

public enum TradeViewMainButtonType {
	EXCHANGE_BUTTON("BTN_STOCK_EXCHANGE", "trademenu", 0),
	MONOPOLY_BUTTON("BTN_MONOPOLY", "monopolmenu", 1),
	TRANSFERS_BUTTON("BTN_TRANSFERS", "tradetransfermenu", 2);

	private String label;
	private String bgImage;
	private int ord;
	private static final Map<Integer, TradeViewMainButtonType> intToTypeMap = new HashMap<Integer, TradeViewMainButtonType>();

	TradeViewMainButtonType(String label, String bgImage, int ord) {
		this.label = label;
		this.bgImage = bgImage;
		this.ord = ord;
	}
	static {
		for(TradeViewMainButtonType tt : TradeViewMainButtonType.values()) {
			intToTypeMap.put(tt.ord, tt);
		}
	}
	public String getLabel() {
		return label;
	}
	public String getBgImage() {
		return bgImage;
	}
	public static TradeViewMainButtonType fromInt(int i) {
		TradeViewMainButtonType tt = intToTypeMap.get(Integer.valueOf(i));
		return tt;
	}
}
