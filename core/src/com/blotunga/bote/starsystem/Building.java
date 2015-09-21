package com.blotunga.bote.starsystem;

public class Building implements Comparable<Building> {
    private int runningNumber; // ID of the building;
    private boolean isOnline; // is the building online?

    public Building() {
        runningNumber = 0;
        isOnline = false;
    }

    public Building(int id) {
        runningNumber = id;
        isOnline = false;
    }

    public int getRunningNumber() {
        return runningNumber;
    }

    public boolean getIsBuildingOnline() {
        return isOnline;
    }

    public void setIsBuildingOnline(boolean isOnline) {
        this.isOnline = isOnline;
    }

    @Override
    public int compareTo(Building arg0) {
        if (runningNumber < arg0.runningNumber)
            return -1;
        else if (runningNumber == arg0.runningNumber)
            return 0;
        else
            return 1;
    }
}
