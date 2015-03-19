package com.lastquestionsoft.lastquestion.ui.intelview;

import com.badlogic.gdx.utils.IntMap;

public enum IntelViewMainButtonType {
	BTN_ASSIGNMENT("BTN_ASSIGNMENT", "intelassignmenu", 0),
	BTN_SPY("BTN_SPY", "intelspymenu", 1),
	BTN_SABOTAGE("BTN_SABOTAGE", "intelsabmenu", 2),
	INFORMATION("INFORMATION", "intelinfomenu", 3),
	BTN_REPORTS("BTN_REPORTS", "intelreportmenu", 4),
	BTN_ATTEMPT("BTN_ATTEMPT", "intelattackmenu", 5);

	private String label;
    private String bgImage;
    private int ord;
    private static final IntMap<IntelViewMainButtonType> intToTypeMap = new IntMap<IntelViewMainButtonType>();
    private IntelViewMainButtonType(String label, String bgImage, int ord) {
        this.label = label;
        this.bgImage = bgImage;
        this.ord = ord;
    }
    static {
        for(IntelViewMainButtonType it : IntelViewMainButtonType.values()) {
            intToTypeMap.put(it.ord, it);
        }
    }
    public String getLabel() {
        return label;
    }
    public String getBgImage() {
        return bgImage;
    }
    public static IntelViewMainButtonType fromInt(int i) {
    	IntelViewMainButtonType it = intToTypeMap.get(Integer.valueOf(i));
        return it;
    }
}
