package com.blotunga.bote.ui.intelview;

import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.intel.IntelObject.IntelObjectSortType;

public enum IntelReportHeader {
    ROUND("ROUND", IntelObjectSortType.BY_ROUND, 130),
    ENEMY("ENEMY", IntelObjectSortType.BY_ENEMY, 475),
    KIND("KIND", IntelObjectSortType.BY_ISSPY, 190),
    TYPE("TYPE", IntelObjectSortType.BY_TYPE, 190);

    private String caption;
    private IntelObjectSortType sortType;
    private float width;

    private IntelReportHeader(String caption, IntelObjectSortType sortType, float width) {
        this.caption = caption;
        this.width = width;
        this.sortType = sortType;
    }

    public String getCaption() {
        if (sortType != IntelObjectSortType.BY_ENEMY)
            return StringDB.getString(caption);
        else
            return StringDB.getString(caption) + " (" + StringDB.getString("TARGET") + ")";
    }

    public float getWidth() {
        return GameConstants.wToRelative(width);
    }

    public IntelObjectSortType sortType() {
        return sortType;
    }
}
