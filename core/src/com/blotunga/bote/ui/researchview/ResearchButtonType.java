package com.blotunga.bote.ui.researchview;

import com.badlogic.gdx.utils.IntMap;

public enum ResearchButtonType {
    NORMAL_BUTTON("BTN_NORMAL", "researchmenu", 0),
    SPECIAL_BUTTON("BTN_SPECIAL", "urmenu", 1),
    SHIPDESIGN_BUTTON("BTN_SHIPDESIGN", "designmenu", 2),
    DATABASE_BUTTON("BTN_DATABASE", "demomenu", 3);

    private String label;
    private String bgImage;
    private int ord;
    private static final IntMap<ResearchButtonType> intToTypeMap = new IntMap<ResearchButtonType>();

    ResearchButtonType(String label, String bgImage, int ord) {
        this.label = label;
        this.bgImage = bgImage;
        this.ord = ord;
    }

    static {
        for (ResearchButtonType rt : ResearchButtonType.values()) {
            intToTypeMap.put(rt.ord, rt);
        }
    }

    public String getLabel() {
        return label;
    }

    public String getBgImage() {
        return bgImage;
    }

    public static ResearchButtonType fromInt(int i) {
        ResearchButtonType rt = intToTypeMap.get(i);
        return rt;
    }
}
