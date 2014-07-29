package com.lastquestionsoft.lastquestion.ships;


public class Ships extends Ship {
	private ShipMap fleet;
	public Ships() {
		fleet = new ShipMap();
	}
	public int getFleetSize() {
		return fleet.getSize();
	}
}
