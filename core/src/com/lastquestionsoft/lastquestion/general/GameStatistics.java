package com.lastquestionsoft.lastquestion.general;

import java.util.Arrays;
import java.util.Iterator;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectFloatMap;
import com.badlogic.gdx.utils.ObjectIntMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResearchType;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.races.Empire;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.starsystem.SystemProd;

public class GameStatistics {
	private int averageTechLevel;	///< Average tech level of all races
	private int averageResourceStorages[]; ///< Average resource storages of the races
	private ObjectIntMap<String> shipPowers;
    private ObjectFloatMap<String> marks_;
    private DemographicsStorage bsp_;
    private DemographicsStorage productivity_;
    private DemographicsStorage military_;
    private DemographicsStorage research_;
    private DemographicsStorage morale_;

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
        marks_ = new ObjectFloatMap<String>();
        bsp_ = new DemographicsStorage();
        productivity_ = new DemographicsStorage();
        military_ = new DemographicsStorage();
        research_ = new DemographicsStorage();
        morale_ = new DemographicsStorage();
	}
    public void reset() {
        averageTechLevel = 0;
        Arrays.fill(averageResourceStorages, 0);
        shipPowers.clear();
        marks_.clear();
        bsp_.clear();
        productivity_.clear();
        military_.clear();
        research_.clear();
        morale_.clear();
    }
    /**
     * Function returns the universewide average techlevel
     * @return
     */
	public int getAverageTechLevel() {
		return averageTechLevel;
	}

    /**
     * Returns the average resource stores
     * @return
     */
    public int[] getAverageResourceStorages() {
        return averageResourceStorages;
    }
    /**
     * Retursn the shippower of a race
     * @param raceID
     * @return
     */
    public int getShipPower(String raceID) {
        return shipPowers.get(raceID, 0);
    }
    /**
     * Function calculates all statistics
     * @param manager
     */
	public void calcStats(ResourceManager manager) {
        reset();
        calcAverageTechLevel(manager);
        calcAverageResourceStorages(manager);
        calcShipPowers(manager);
        calcDemographicsSystem(manager);
        calcDemographicsMilitary(manager);
        calcMarks();
    }
    private void calcAverageTechLevel(ResourceManager manager) {
        int races = 0;
        averageTechLevel = 0;

        ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
        for(int i = 0; i < majors.size; i++) {
            Empire empire = majors.getValueAt(i).getEmpire();
            if(empire.countSystems() > 0) {
                for(int j = ResearchType.BIO.getType(); j <= ResearchType.WEAPON.getType(); j++) {
                    ResearchType rt = ResearchType.fromInt(j);
                    averageTechLevel += empire.getResearch().getResearchLevel(rt);
                }
                races++;
            }
        }
        if(races != 0)
            averageTechLevel = averageTechLevel/(6*races);
    }
    private void calcAverageResourceStorages(ResourceManager manager) {
        int races = 0;
        ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
        for(int i = ResourceTypes.TITAN.getType(); i <= ResourceTypes.DERITIUM.getType(); i++) {
            averageResourceStorages[i] = 0;
            for (int r = 0; r < majors.size; r++) {
                Empire empire = majors.getValueAt(r).getEmpire();
                if(empire.countSystems() > 0) {
                    averageResourceStorages[i] += empire.getStorage()[i];
                    races++;
                }
            }
            if(races != 0)
                averageResourceStorages[i] /= races;
        }
    }
    private void calcShipPowers(ResourceManager manager) {
        ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
        for (int r = 0; r < majors.size; r++)
            shipPowers.put(majors.getKeyAt(r), manager.getSectorAI().getCompleteDanger(majors.getKeyAt(r)));
    }
    private void calcDemographicsSystem(ResourceManager manager) {
        ObjectFloatMap<String> bsp = new ObjectFloatMap<String>();
        ObjectFloatMap<String> productivity = new ObjectFloatMap<String>();
        ObjectFloatMap<String> research = new ObjectFloatMap<String>();
        ObjectFloatMap<String> morale = new ObjectFloatMap<String>();
        ObjectFloatMap<String> count = new ObjectFloatMap<String>();
        Array<StarSystem> systems = manager.getUniverseMap().getStarSystems();
        for(StarSystem ss : systems) {
            if(!ss.isMajorized())
                continue;
            SystemProd prod = ss.getProduction();
            float oldvalue = bsp.get(ss.getOwnerId(), 0.0f);
            bsp.put(ss.getOwnerId(), (oldvalue + prod.getCreditsProd()));
            float resProd = 0.0f;
            for(int i = ResourceTypes.TITAN.getType(); i <= ResourceTypes.IRIDIUM.getType(); i++) {
                ResourceTypes rt = ResourceTypes.fromResourceTypes(i);
                resProd += prod.getResourceProd(rt);
            }
            resProd /= 2.5;
            oldvalue = productivity.get(ss.getOwnerId(), 0.0f);
            productivity.put(ss.getOwnerId(), (oldvalue + prod.getIndustryProd() + resProd));
            oldvalue = research.get(ss.getOwnerId(), 0.0f);
            research.put(ss.getOwnerId(), (oldvalue + prod.getResearchProd()));
            oldvalue = morale.get(ss.getOwnerId(), 0.0f);
            morale.put(ss.getOwnerId(), (oldvalue + ss.getMorale()));
            oldvalue = count.get(ss.getOwnerId(), 0.0f);
            count.put(ss.getOwnerId(), (oldvalue + 1));
        }
        for(Iterator<ObjectFloatMap.Entry<String>> iter = morale.entries().iterator(); iter.hasNext();) {
            ObjectFloatMap.Entry<String> e = iter.next();
            e.value /= count.get(e.key, 1.0f);
        }
        bsp_ = internalCalcDemographics(bsp_, bsp);
        productivity_ = internalCalcDemographics(productivity_, productivity);
        research_ = internalCalcDemographics(research_, research);
        morale_ = internalCalcDemographics(morale_, morale);
    }
    private void calcDemographicsMilitary(ResourceManager manager) {
        ObjectFloatMap<String> military = new ObjectFloatMap<String>();
        //init map with all majors set to 0, so that even majors without ships are represented
        ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
        for (int r = 0; r < majors.size; r++)
            military.put(majors.getKeyAt(r), 0.0f);
        //and iterate through all ships
        for(int i = 0; i < manager.getUniverseMap().getShipMap().getSize(); i++) {
            Ships s = manager.getUniverseMap().getShipMap().getAt(i);
            //stations and alien ships are not included
            if(s.isStation() || s.getOwner().isMinor())
                continue;
            int power = s.getCompleteOffensivePower(true, true, true);
            float oldValue = military.get(s.getOwnerId(), 0.0f);
            military.put(s.getOwnerId(), (oldValue + (power + power/2)));
        }
        military_ = internalCalcDemographics(military_, military);
    }
    private DemographicsStorage internalCalcDemographics(DemographicsStorage store, ObjectFloatMap<String> m) {
        store.values = m;
        class FloatSorter implements Comparable<FloatSorter> {
            String id;
            float value;
            FloatSorter(String id, float value) {
                this.id = id;
                this.value = value;
            }
            @Override
            public int compareTo(FloatSorter o) {
                if(value < o.value)
                    return -1;
                else if(value == o.value)
                    return 0;
                else return 1;
            }
        }
        Array<FloatSorter> sortedVec = new Array<FloatSorter>();
        for(Iterator<ObjectFloatMap.Entry<String>> iter = m.entries().iterator(); iter.hasNext();) {
            ObjectFloatMap.Entry<String> e = iter.next();
            sortedVec.add(new FloatSorter(e.key, e.value));
        }
        sortedVec.sort();
        sortedVec.reverse();

        int currentRank = 1;
        float betterValue = sortedVec.first().value;
        for(int i = 0; i < sortedVec.size; i++) {
            FloatSorter fs = sortedVec.get(i);
            if(fs.value < betterValue)
                currentRank++;
            store.places.put(fs.id, currentRank);
            store.average += fs.value;
            betterValue = fs.value;
        }
        store.average /= sortedVec.size;
        store.first = sortedVec.first().value;
        store.last = sortedVec.get(sortedVec.size-1).value;
        return store;
    }
    private void calcMarks() {
        calcMarksForDemoType(bsp_, false);
        calcMarksForDemoType(productivity_, false);
        calcMarksForDemoType(military_, false);
        calcMarksForDemoType(research_, false);
        calcMarksForDemoType(morale_, true);
    }
    private void calcMarksForDemoType(DemographicsStorage store, boolean doAverage) {
        int countOfMajors = store.values.size;
        for(Iterator<ObjectFloatMap.Entry<String>> iter = store.values.entries().iterator(); iter.hasNext();) {
            ObjectFloatMap.Entry<String> e = iter.next();
            double first = store.first;
            double last = store.last;
            float mark = 1.0f;
            if(!GameConstants.Equals(first, last))
                mark = (float)((e.value - last) / (first - last) * (1.0 - countOfMajors) + countOfMajors);
            marks_.put(e.key, marks_.get(e.key, 0.0f) + mark);
            if(doAverage)
                marks_.put(e.key, (marks_.get(e.key, 0.0f)/(DemoType.MORAL.ordinal() + 1.0f)));
        }
    }
    //TODO: various getters
}
