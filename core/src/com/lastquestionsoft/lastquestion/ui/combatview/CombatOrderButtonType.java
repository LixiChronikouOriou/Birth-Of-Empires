package com.lastquestionsoft.lastquestion.ui.combatview;

import com.lastquestionsoft.lastquestion.constants.CombatTactics;

public enum CombatOrderButtonType {
    ATTACK_BUTTON("BTN_ATTACK", CombatTactics.CT_ATTACK),
    AVOID_BUTTON("BTN_AVOID", CombatTactics.CT_AVOID),
    RETREAT_BUTTON("BTN_RETREAT", CombatTactics.CT_RETREAT);

    private String label;
    private CombatTactics tactic;

    CombatOrderButtonType(String label, CombatTactics tactic) {
        this.label = label;
        this.tactic = tactic;
    }
    public String getLabel() {
        return label;
    }
    public CombatTactics getCombatTactics() {
    	return tactic;
    }
}
