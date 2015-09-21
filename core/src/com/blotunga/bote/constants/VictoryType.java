package com.blotunga.bote.constants;

public enum VictoryType {
    VICTORYTYPE_ELIMINATION("VC_ELIMINATION"),	///< only surviving race
    VICTORYTYPE_DIPLOMACY("VC_DIPLOMACY"),		///< over 50% of races are members or alliance (at least 10)
    VICTORYTYPE_CONQUEST("VC_CONQUEST"),		///< over 50% of the inhabited systems are conquered (at least 10)
    VICTORYTYPE_RESEARCH("VC_RESEARCH"),		///< special research #10 was researched
    VICTORYTYPE_COMBATWINS("VC_COMBAT"),		///< current round / 4 ship combat wins (at least 50)
    VICTORYTYPE_SABOTAGE("VC_SECURITY");		///< current round * 2 successful sabotage actions (at least 500)

    private String dbName;

    private VictoryType(String dbName) {
        this.dbName = dbName;
    }

    public String getDBName() {
        return dbName;
    }
}
