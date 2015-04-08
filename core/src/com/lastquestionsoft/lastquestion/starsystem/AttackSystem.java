package com.lastquestionsoft.lastquestion.starsystem;

import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.constants.CombatTactics;
import com.lastquestionsoft.lastquestion.constants.ShipOrder;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.ships.ShipMap;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.troops.Troop;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class AttackSystem {
	private Array<Ships> ships;				///< contains all ships that are involved
	private Array<Troop> troops;			///< contains all troops that are involved
	private Race defender;					///< defending race
	private StarSystem system;				///< System where the attack happens
	private IntPoint coord;					///< coordinate of the system
	private Array<String> news;				///< events
	private boolean troopsInvolved;
	private boolean assaultShipInvolved;
	private float killedPop;
	private int destroyedBuildings;

	public AttackSystem() {
		ships = new Array<Ships>();
		troops = new Array<Troop>();
		defender = null;
		system = null;
		coord = new IntPoint();
		news = new Array<String>();
		troopsInvolved = false;
		assaultShipInvolved = false;
		killedPop = 0.0f;
		destroyedBuildings = 0;
	}
	public Array<String> getNews() {
		return news;
	}
	public float getKilledPop() {
		return killedPop;
	}
	public int getDestroyedBuildings() {
		return destroyedBuildings;
	}
	public boolean isTroopsInvolved() {
		return troopsInvolved;
	}
	/**
	 * The function initalizes the object
	 * @param defender
	 * @param system
	 * @param ships
	 */
	public void Init(Race defender, StarSystem system, ShipMap shipMap) {
		this.defender = defender;
		this.system = system;
		coord = system.getCoordinates();
		troopsInvolved = false;
		assaultShipInvolved = false;
		killedPop = 0.0f;
		destroyedBuildings = 0;

		ships.clear();
		for(int i = 0; i < shipMap.getSize(); i++) {
			Ships s = shipMap.getAt(i);
			if(s.getCoordinates().equals(coord) && s.getCurrentOrder() == ShipOrder.ATTACK_SYSTEM) {
				if(s.getCombatTactics() != CombatTactics.CT_RETREAT)
					ships.add(s);

				//if the ship has a fleet, add them also
				for(int j = 0; j < s.getFleetSize(); j++) {
					Ships ship = s.getFleet().getAt(j);
					if(ship.getCombatTactics() != CombatTactics.CT_RETREAT)
						ships.add(ship);
				}
			}
		}
	}
	//TODO: boolean calculate()
}
