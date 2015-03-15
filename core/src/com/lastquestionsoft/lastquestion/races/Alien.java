package com.lastquestionsoft.lastquestion.races;

import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.ai.MinorAI;
import com.lastquestionsoft.lastquestion.constants.PlayerRaces;
import com.lastquestionsoft.lastquestion.constants.RaceProperty;

public class Alien extends Minor{
    public Alien() {
        this(null);
    }
    public Alien(ResourceManager res) {
        super(res, RaceType.RACE_TYPE_ALIEN);
    }
    @Override
    public int create(String[] info, int pos) {
        raceID = info[pos++].trim().replaceFirst(":", "");;
        name = info[pos++].trim();
        description = info[pos++].trim();

        graphicFile = info[pos++].trim().replaceFirst(".bop", "");
        technologicalProgress = Integer.parseInt(info[pos++].trim());

        String[] raceProps = info[pos++].trim().split(",");
        for(int i = 0; i < raceProps.length; i++) {
            RaceProperty prop = RaceProperty.fromInt(Integer.parseInt(raceProps[i].trim()));
            setRaceProperty(prop, true);
        }
        specialAbility = Integer.parseInt(info[pos++].trim());
        spaceFlight = Integer.parseInt(info[pos++].trim()) == 0 ? false : true;
        corruptibility = Integer.parseInt(info[pos++].trim());
        shipNumber = PlayerRaces.MINORNUMBER.getType();
        diplomacyAI = new MinorAI(resourceManager, this);
        return  pos;
    }
    public static Alien toAlien(Race race) {
        if(race != null && race.isAlien())
            return (Alien)race;
        else
            return null;
    }
}
