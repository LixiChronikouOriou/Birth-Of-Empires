package com.lastquestionsoft.lastquestion.ui.combatview;

import com.lastquestionsoft.lastquestion.constants.CombatOrder;

public enum CombatDecisionButtonType {
    DETAILS_BUTTON("BTN_DETAILS", CombatOrder.USER),
    HAILING_BUTTON("BTN_HAILING", CombatOrder.HAILING),
    RETREAT_BUTTON("BTN_RETREAT", CombatOrder.RETREAT),
    AUTOCOMBAT_BUTTON("BTN_AUTOCOMBAT", CombatOrder.AUTOCOMBAT);

    private String label;
    private CombatOrder ord;

    CombatDecisionButtonType(String label, CombatOrder ord) {
        this.label = label;
        this.ord = ord;
    }
    public String getLabel() {
        return label;
    }
    public CombatOrder getCombatOrder() {
    	return ord;
    }
}
