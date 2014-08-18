package com.lastquestionsoft.lastquestion.starsystem;

public class Building {
	private int runningNumber; // ID of the building;
	private boolean isOnline; // is the building online?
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
}
