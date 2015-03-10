package com.lastquestionsoft.lastquestion.ai;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectSet;
import com.lastquestionsoft.lastquestion.constants.CombatOrder;
import com.lastquestionsoft.lastquestion.galaxy.Anomaly;
import com.lastquestionsoft.lastquestion.races.RaceController;
import com.lastquestionsoft.lastquestion.ships.Ships;


public class CombatAI {
	/**
	 * This function calculates the tactics of all ships which are involved in the battle
	 * @param involvedShips
	 * @param races
	 * @param combatOrders
	 * @param anomaly
	 * @return - true if a battle can be fought
	 */
	public static boolean calcCombatTactics(Array<Ships> involvedShips, RaceController races, ArrayMap<String, CombatOrder> combatOrders, Anomaly anomaly) {
		applyCombatOrders(involvedShips, races, combatOrders, anomaly);
		//TODO:

		return true;
	}
	/**
	 * The function sets the tactic for the race before the battle
	 * @param involvedShips
	 * @param races
	 * @param combatOrders
	 * @param anomaly
	 */
	private static void applyCombatOrders(Array<Ships> involvedShips, RaceController races, ArrayMap<String, CombatOrder> combatOrders, Anomaly anomaly) {
		ObjectSet<String> involvedRaces = new ObjectSet<String>();
		for(int i = 0; i < involvedShips.size; i++)
			involvedRaces.add(involvedShips.get(i).getOwnerId());
		ObjectSet<String> involvedRacesCpy = new ObjectSet<String>(involvedRaces);//so that we can iterate nested
		//TODO: from here
	}
}
