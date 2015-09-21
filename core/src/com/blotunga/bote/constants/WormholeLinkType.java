package com.blotunga.bote.constants;

public enum WormholeLinkType {
    LINK_NONE(""),
    LINK_UNSTABLE("UNSTABLE"),
    LINK_STABLE("STABLE");

    private String dbString;

    private WormholeLinkType(String dbString) {
        this.dbString = dbString;
    }

    public String getDBName() {
        return dbString;
    }
}
