package com.blotunga.bote.ui.empireview;

import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.troops.TroopInfo;
import com.blotunga.bote.utils.IntPoint;

public class TroopInfoForOverview extends TroopInfo implements Comparable<TroopInfoForOverview> {
    public enum TroopSortType {
        BY_NAME,
        BY_CURRENTSECTOR,
        BY_SPACE,
        BY_ATTACK,
        BY_DEFENSE,
        BY_MORALE,
        BY_EXP,
        BY_INSHIP,
        BY_MAINTAINANCE,
    }

    private static TroopSortType sortType = TroopSortType.BY_NAME;
    private String currentPlace;
    private boolean inShip;
    private IntPoint coord;

    public TroopInfoForOverview(TroopInfo ti, IntPoint coord, String currentPlace, boolean inShip) {
        super(ti);
        this.coord = new IntPoint(coord);
        this.currentPlace = currentPlace;
        this.inShip = inShip;
    }

    public String getCurrentPlace() {
        return currentPlace;
    }

    public boolean isInShip() {
        return inShip;
    }

    public IntPoint getCoord() {
        return coord;
    }

    public static void setSortType(TroopSortType tst) {
        sortType = tst;
    }

    @Override
    public int compareTo(TroopInfoForOverview other) {
        switch (sortType) {
            case BY_NAME:
                return getName().compareTo(other.getName());
            case BY_CURRENTSECTOR:
                return currentPlace.compareTo(other.currentPlace);
            case BY_SPACE:
                return GameConstants.compare(getSize(), other.getSize());
            case BY_ATTACK:
                return GameConstants.compare(getOffense(), other.getOffense());
            case BY_DEFENSE:
                return GameConstants.compare(getDefense(), other.getDefense());
            case BY_MORALE:
                return GameConstants.compare(getMoralValue(), other.getMoralValue());
            case BY_EXP:
                return GameConstants.compare(experience, other.experience);
            case BY_INSHIP:
                return GameConstants.compare(inShip, other.inShip);
            case BY_MAINTAINANCE:
                return GameConstants.compare(getMaintenanceCosts(), other.getMaintenanceCosts());
        }
        return 0;
    }
}
