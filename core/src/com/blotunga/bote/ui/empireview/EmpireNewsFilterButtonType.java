package com.blotunga.bote.ui.empireview;

import com.blotunga.bote.general.EmpireNews.EmpireNewsType;

public enum EmpireNewsFilterButtonType {
    BUTTON_ALL("BTN_ALL", EmpireNewsType.NO_TYPE),
    BUTTON_ECONOMY("BTN_ECONOMY", EmpireNewsType.ECONOMY),
    BUTTON_RESEARCH("BTN_RESEARCH", EmpireNewsType.RESEARCH),
    BUTTON_SECURITY("BTN_SECURITY", EmpireNewsType.SECURITY),
    BUTTON_DIPLOMACY("BTN_DIPLOMACY", EmpireNewsType.DIPLOMACY),
    BUTTON_MILITARY("BTN_MILITARY", EmpireNewsType.MILITARY);

    private String label;
    private EmpireNewsType type;

    EmpireNewsFilterButtonType(String label, EmpireNewsType type) {
        this.label = label;
        this.type = type;
    }

    public String getLabel() {
        return label;
    }

    public EmpireNewsType getType() {
        return type;
    }
}
