package com.blotunga.bote.ui.empireview;

public enum EmpireShipOverviewFilterType {
    CURRENT("BTN_CURRENTS"),
    LOST("BTN_LOST"),
    TROOPS("BTN_TROOPS");

    private String label;

    private EmpireShipOverviewFilterType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
