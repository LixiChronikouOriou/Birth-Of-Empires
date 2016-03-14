package com.blotunga.bote.ui.empireview;

public enum EmpireMilitaryOverviewFilterType {
    CURRENT("BTN_CURRENTS"),
    LOST("BTN_LOST"),
    TROOPS("BTN_TROOPS");

    private String label;

    EmpireMilitaryOverviewFilterType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
