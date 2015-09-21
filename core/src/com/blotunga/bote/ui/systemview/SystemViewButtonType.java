package com.blotunga.bote.ui.systemview;

import com.badlogic.gdx.utils.IntMap;

public enum SystemViewButtonType {
    BUILD_LIST_BUTTON("BTN_BUILDMENUE", "buildmenu", 0),
    PRODUCTION_BUTTON("BTN_WORKERSMENUE", "workmenu", 1),
    ENERGY_BUTTON("BTN_ENERGYMENUE", "energymenu", 2),
    BUILDING_OVERVIEW_BUTTON("BTN_BUILDING_OVERVIEWMENUE", "overviewmenu", 3),
    TRADE_BUTTON("BTN_TRADEMENUE", "systrademenu", 4),
    SYSTEM_MANAGER_BUTTON("BTN_SYSTEMMANAGER", "top5menu", 5);

    private String label;
    private String bgImage;
    private int ord;
    private static final IntMap<SystemViewButtonType> intToTypeMap = new IntMap<SystemViewButtonType>();

    SystemViewButtonType(String label, String bgImage, int ord) {
        this.label = label;
        this.bgImage = bgImage;
        this.ord = ord;
    }

    static {
        for (SystemViewButtonType st : SystemViewButtonType.values()) {
            intToTypeMap.put(st.ord, st);
        }
    }

    public String getLabel() {
        return label;
    }

    public String getBgImage() {
        return bgImage;
    }

    public static SystemViewButtonType fromInt(int i) {
        SystemViewButtonType st = intToTypeMap.get(i);
        return st;
    }
}