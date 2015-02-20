package com.lastquestionsoft.lastquestion.general;

import java.util.Arrays;

import com.badlogic.gdx.utils.ObjectFloatMap;
import com.badlogic.gdx.utils.ObjectIntMap;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;

public class GameStatistics {
	private int averageTechLevel;	///< Average tech level of all races
	private int averageResourceStorages[]; ///< Average resource storages of the races
	private ObjectIntMap<String> shipPowers;
    private ObjectFloatMap<String> marks;
    private DemographicsStorage bsp;
    private DemographicsStorage productivity;
    private DemographicsStorage military;
    private DemographicsStorage research;
    private DemographicsStorage morale;

	private enum DemoType {
        BSP,
        PRODUCTIVITY,
        MILITARY,
        RESEARCH,
        MORAL
    }
    private class DemographicsStorage{
        ObjectIntMap<String> places;
        ObjectFloatMap<String> values;
        float average;
        float first;
        float last;
        public DemographicsStorage() {
            places = new ObjectIntMap<String>();
            values = new ObjectFloatMap<String>();
            average = 0;
            first = 0;
            last = 0;
        }
        public void clear(){
            places.clear();
            values.clear();
            average = 0;
            first = 0;
            last = 0;
        }
    }

	public GameStatistics() {
        averageTechLevel = 0;
		averageResourceStorages = new int[ResourceTypes.DERITIUM.getType() + 1];
		Arrays.fill(averageResourceStorages, 0);
		shipPowers = new ObjectIntMap<String>();
        marks = new ObjectFloatMap<String>();
        bsp = new DemographicsStorage();
        productivity = new DemographicsStorage();
        military = new DemographicsStorage();
        research = new DemographicsStorage();
        morale = new DemographicsStorage();
	}

    /**
     * Function returns the universewide average techlevel
     * @return
     */
	public int getAverageTechLevel() {
		return averageTechLevel;
	}
	//TODO: continue
}
