package com.blotunga.bote.ui.empireview;

public enum EmpireSystemOverviewFilterType {
    EMPIREVIEW_SYSTEMS_NORMAL("BTN_PRODUCTION"),
    EMPIREVIEW_SYSTEMS_RESOURCE("BTN_RESOURCES"),
    EMPIREVIEW_SYSTEMS_DEFENCE("BTN_DEFENCES"),
    EMPIREVIEW_SYSTEMS_EXPANSION("BTN_EXPANSION");

    private String label;

    private EmpireSystemOverviewFilterType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
