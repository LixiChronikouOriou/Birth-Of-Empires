package com.lastquestionsoft.lastquestion.general;

import java.util.Arrays;

import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;

public class GameStatistics {
	private int averageTechLevel;	///< Average tech level of all races
	private int averageResourceStorages[]; ///< Average resource storages of the races
	private ObjectMap<String, Integer> shipPowers;
	//TODO: rest

	public GameStatistics() {
		averageResourceStorages = new int[ResourceTypes.DERITIUM.getType() + 1];
		Arrays.fill(averageResourceStorages, 0);
		shipPowers = new ObjectMap<String, Integer>();
	}
	public int getAverageTechLevel() {
		return averageTechLevel;
	}
	//TODO: continue
}
