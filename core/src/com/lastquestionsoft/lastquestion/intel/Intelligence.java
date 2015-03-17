package com.lastquestionsoft.lastquestion.intel;

import com.badlogic.gdx.utils.ObjectIntMap;

public class Intelligence {
    private String raceID;          ///< race which owns this Intelligence object
    private String responsibleRace; ///< race which can be blamed for our actions
    private int securityPoints;     ///< global number of produced intelligence points
    private int innerStorage;       ///< number of SP for internal security
    private ObjectIntMap<String> spStorage[]; ///< stores the cumulated espionage and sabotage points
    private int innerSecurityBonus; ///< bonus on inner security
    private int economyBonus[];     ///< economy bonus on espionage and sabotage
    private int scienceBonus[];     ///< science bouns on espionage and sabotage
    private int militaryBonus[];    ///< military bonus on espionage and sabotage
    private ObjectIntMap<String> agressiveness[]; ///< the agressiveness of espionage actions
    private IntelAssignment assignment; ///< the settings for the different intelligence fields
    private IntelReports reports;   ///< all intel reports
    transient private IntelInfo intelInfo;    ///< info about other races - doesn't needs to be serialized as it's calculated on demand

    // TODO:
    public IntelReports getIntelReports() {
    	return reports;
    }
}
