package com.lastquestionsoft.lastquestion.ships;

import com.lastquestionsoft.lastquestion.constants.ShipType;

public class Ship {
	private ShipType type;
	public Ship() {
		type = ShipType.PROBE;
	}

	public ShipType getShipType() {
		return type;
	}
	public boolean isStation() {
		return type == ShipType.OUTPOST || type == ShipType.STARBASE;
	}
	public boolean isAlien(){
		return type == ShipType.ALIEN;
	}
}
