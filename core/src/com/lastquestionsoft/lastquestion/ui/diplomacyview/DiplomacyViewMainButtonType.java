package com.lastquestionsoft.lastquestion.ui.diplomacyview;

import java.util.HashMap;
import java.util.Map;

public enum DiplomacyViewMainButtonType {
    INFO_BUTTON("BTN_INFORMATION", "diploinfomenu", 0),
    OFFER_BUTTON("OFFER", "diplooutmenu", 1),
    RECEIVED_BUTTON("RECEIPT", "diploinmenu", 2);

    private String label;
    private String bgImage;
    private int ord;
    private static final Map<Integer, DiplomacyViewMainButtonType> intToTypeMap = new HashMap<Integer, DiplomacyViewMainButtonType>();

    DiplomacyViewMainButtonType(String label, String bgImage, int ord) {
        this.label = label;
        this.bgImage = bgImage;
        this.ord = ord;
    }
    static {
        for(DiplomacyViewMainButtonType et : DiplomacyViewMainButtonType.values()) {
            intToTypeMap.put(et.ord, et);
        }
    }
    public String getLabel() {
        return label;
    }
    public String getBgImage() {
        return bgImage;
    }
    public static DiplomacyViewMainButtonType fromInt(int i) {
        DiplomacyViewMainButtonType et = intToTypeMap.get(Integer.valueOf(i));
        return et;
    }

}
