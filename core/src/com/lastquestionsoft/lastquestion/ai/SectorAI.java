package com.lastquestionsoft.lastquestion.ai;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectIntMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.races.starmap.StarMap;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class SectorAI {
    public class SectorToTerraform implements Comparable<SectorToTerraform> {
        int pop;
        IntPoint p;
        SectorToTerraform(int pop, IntPoint p) {
            this.pop = pop;
            this.p = new IntPoint(p);
        }
        @Override
        public int compareTo(SectorToTerraform o) {
            if(pop < o.pop)
                return -1;
            else if(pop == o.pop)
                return 0;
            else
                return 1;
        }
    }

    private ResourceManager manager;
    /// This holds the added offensive and defensive powers of the races for each sector. These show the strength of the ships
    /// String -> raceID; IntPoint -> coordinate; int -> strength
    private ArrayMap<String, ObjectIntMap<IntPoint>> dangers;
    /// This holds the added offensive and defensive powers of the races for each sector, but only the warships
    /// String -> raceID; IntPoint -> coordinate; int -> strength
    private ArrayMap<String, ObjectIntMap<IntPoint>> combatShipDangers;
    /// This holds the complete ship strength of a race
    private ObjectIntMap<String> completeDanger;
    /// This holds the sector in which a race has the highest ship accumulation without stations
    private ArrayMap<String, IntPoint> highestShipDanger;
    /// This holds the sector in which the race should build an outpost
    private ArrayMap<String, StarMap.BaseSector> stationBuild;
    /// This holds the sectors which are the most promising to terraform
    private ArrayMap<String, Array<SectorToTerraform>> sectorsToTerraform;
    /// This holds the sectors of the minors, which are yet unknown but can fly there to meet them
    private ArrayMap<String, Array<IntPoint>> minorRaceSectors;
    /// This holds the possible offensive targets of a race, can be a fleet or outpost
    private ArrayMap<String, Array<IntPoint>> offensiveTargets;
    /// This holds the possible systems which can be bombarded in case of a war
    private ArrayMap<String, Array<IntPoint>> bombardTargets;
    /// This holds the number of colony ships of a race
    private ObjectIntMap<String> coloShips;
    /// This holds the number of transporter ships of a race
    private ObjectIntMap<String> transportShips;

    public SectorAI(ResourceManager manager) {
        this.manager = manager;
        dangers = new ArrayMap<String, ObjectIntMap<IntPoint>>();
        combatShipDangers = new ArrayMap<String, ObjectIntMap<IntPoint>>();
        completeDanger = new ObjectIntMap<String>();
        highestShipDanger = new ArrayMap<String, IntPoint>();
        stationBuild = new ArrayMap<String, StarMap.BaseSector>();
        sectorsToTerraform = new ArrayMap<String, Array<SectorToTerraform>>();
        minorRaceSectors = new ArrayMap<String, Array<IntPoint>>();
        offensiveTargets = new ArrayMap<String, Array<IntPoint>>();
        bombardTargets = new ArrayMap<String, Array<IntPoint>>();
        coloShips = new ObjectIntMap<String>();
        transportShips = new ObjectIntMap<String>();
        clear();
    }
    public void clear() {
        ArrayMap<String, Race> races = manager.getRaceController().getRaces();
        highestShipDanger.clear();
        for(int i = 0; i < races.size; i++) {
            highestShipDanger.put(races.getKeyAt(i), new IntPoint());
        }
        dangers.clear();
        combatShipDangers.clear();
        completeDanger.clear();
        stationBuild.clear();
        sectorsToTerraform.clear();
        minorRaceSectors.clear();
        offensiveTargets.clear();
        bombardTargets.clear();
        coloShips.clear();
        transportShips.clear();
    }
}
