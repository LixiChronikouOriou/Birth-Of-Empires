package com.lastquestionsoft.lastquestion.ships;

import java.util.Iterator;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.ShipType;
import com.lastquestionsoft.lastquestion.races.starmap.StarMap;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.IntPoint;


public class ShipMap implements Disposable  {
	private ArrayMap<Integer, Ships> ships;// internal container with the Ships
	private Integer nextKey;// used to give newly added Ships their keys
	private int currentShip; // helper variable
	private int fleetShip;	// helper variable
	private boolean mapTile ;
	private Array<StarSystem> systems;
	public ShipMap() {
		this(null, false);
	}
	//This counter is incremented each time a ships is added, and only resetted when the shipmap is completely
	//empty, when loading a savegame and at turn change.
	public ShipMap(Array<StarSystem> systems, boolean mapTile) {
		nextKey = 0;
		this.mapTile = mapTile;
		this.systems = systems;
		ships = new ArrayMap<Integer, Ships>(false, 16);
		currentShip = -1;
		fleetShip = -1;
	}
	private Integer nextKey() {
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
	public int add(Ships ship) {
		int key = nextKey();
		if(systems != null) {
			IntPoint coord = ship.getCoordinates();
			systems.get(StarMap.coordsToIndex(coord)).addShip(ship);
		}
		if(getSize() == 1) {
			fleetShip = 0;
			currentShip = 0;
		}
		if(mapTile)
			ship.setMapTileKey(key);
		else
			ship.setKey(key);
		ships.put(key, ship);
		return getSize() - 1;
	}
	public void append(ShipMap other) {
		for(Entry<Integer, Ships> s : other.ships)
			add(s.value);
	}
	public void reset() {
		ships.clear();
		currentShip = -1;
		fleetShip = -1;
		nextKey = 0;
		if(systems != null) {
			for(StarSystem s : systems)
				s.clearShips();
		}
	}
	public boolean empty() {
		return ships.size == 0;
	}
	private int updateSpecialShip(int ship, int toErase) {
		if(ship != toErase)
			return -1;
		if(ship != 0)
			return --ship;
		else if(ship != ships.size - 1)
			return ++ship;
		return -1;
	}
	public void eraseAt(int index) {
		currentShip = updateSpecialShip(currentShip, index);
		fleetShip = updateSpecialShip(fleetShip, index);
		if(systems != null) {
			IntPoint coord = ships.getValueAt(index).getCoordinates();
			systems.get(StarMap.coordsToIndex(coord)).eraseShip(ships.getValueAt(index));
		}
		ships.getValueAt(index).dispose();
		ships.removeIndex(index);
		if(empty())
			reset();
	}
	public Ships getAt(int index) {
		return ships.getValueAt(index);
	}
	public ArrayMap<Integer, Ships> getShipMap() {
		return ships;
	}
	public Ships getAtKey(int key) {
		return ships.get(key);
	}
	public int getShipKey(Ships ship) {
		return ships.getKey(ship, true);
	}
	public int getSize() {
		return ships.size;
	}
	public void setCurrentShip(int index){
		if(index < ships.size)
			currentShip = index;
		else
			currentShip = ships.size - 1;
	}
	public void setCurrentShip(Integer key) {
		currentShip = ships.indexOfKey(key);
	}
	public int currentShip() {
		return currentShip;
	}
	public void setFleetShip(int index) {
		if(index < ships.size)
			fleetShip = index;
		else
			fleetShip = ships.size - 1;
	}
	public void setFleetShip(Integer key) {
		if(key != null)
			fleetShip = ships.indexOfKey(key);
	}
	public int fleetShip() {
		return fleetShip;
	}
	public Ships getLeader(Ships ship) {
		for(Entry<Integer, Ships>  e: ships){
			if(e.value == ship)
				return e.value;

			if(!e.value.getOwnerId().equals(ship.getOwnerId()))
				continue;
			for(int i = 0; i < e.value.getFleet().getSize(); i++){
				if(e.value.getFleet().ships.getValueAt(i) == ship)
					return e.value;
			}
		}
		return null;
	}
	public void setStarSystems(Array<StarSystem> systems) {
		this.systems = systems;
	}
	public void setResourceManager(ResourceManager res) {
		for(Iterator<Entry<Integer, Ships>> iter = ships.entries().iterator(); iter.hasNext(); ) {
			Entry<Integer, Ships> e = iter.next();
			e.value.setResourceManager(res);
		}
	}
	public void writeShipMap(Kryo kryo, Output output) {
		output.writeInt(ships.size);
		for(int i = 0; i < ships.size; i++)
			kryo.writeObject(output, ships.getValueAt(i));
	}
	public void readShipMap(Kryo kryo, Input input) {
		reset();
		int size = input.readInt();
		for(int i = 0; i < size; i++) {
			Ships s = kryo.readObject(input, Ships.class);
			add(s);
		}
	}
	@Override
	public void dispose() {
		for(int i = 0; i < ships.size; i++)
			ships.getValueAt(i).dispose();
	}
}
