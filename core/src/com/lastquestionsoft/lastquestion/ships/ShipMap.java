package com.lastquestionsoft.lastquestion.ships;

import java.util.Iterator;

import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.constants.ShipType;


public class ShipMap {
	private ObjectMap<Integer, Ships> ships;// internal container with the Ships
	private Integer nextKey;// used to give newly added Ships their keys
	//This counter is incremented each time a ships is added, and only resetted when the shipmap is completely
	//empty, when loading a savegame and at turn change.
	public ShipMap() {
		nextKey = 0;
		ships = new ObjectMap<Integer, Ships>();
	}
	Integer nextKey() {
		return nextKey++;
	}
	/**
	 * returns the ships found of a given type
	 * @param type
	 * @return null if non found
	 */
	public Ships findShipOfType(ShipType type){
		for(Iterator<Entry<Integer, Ships>> iter = ships.entries().iterator(); iter.hasNext();) {
			Entry<Integer, Ships> e = iter.next();
			if(e.value.getShipType() == type)
				return e.value;
		}
		return null;
	}
	public ObjectMap<Integer, Ships> getShipMap() {
		return ships;
	}
	public int getSize() {
		return ships.size;
	}
}
