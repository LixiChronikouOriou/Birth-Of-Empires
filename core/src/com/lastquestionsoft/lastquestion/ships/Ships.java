package com.lastquestionsoft.lastquestion.ships;

import com.lastquestionsoft.lastquestion.ResourceManager;

public class Ships extends Ship {
	private ShipMap fleet;
	public Ships(ResourceManager res) {
		super(res);
		fleet = new ShipMap();
	}
	public int getFleetSize() {
		return fleet.getSize();
	}
}
