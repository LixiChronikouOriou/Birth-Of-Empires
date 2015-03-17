package com.lastquestionsoft.lastquestion.intel;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ObjectIntMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.races.Major;

public class IntelCalc {
    private ResourceManager manager;

    public IntelCalc(ResourceManager manager) {
        this.manager = manager;
    }
    /**
     * This function calculates all of the intel actions and also it makes all changes. It also sends the relevant messages to the affected empires
     * @param race
     */
    public void startCalc(Major race) {
        ObjectIntMap<String> spySP = new ObjectIntMap<String>();
        ObjectIntMap<String> sabSP = new ObjectIntMap<String>();

        Intelligence intel = race.getEmpire().getIntelligence();

        //A possible sabotage will be executed before all actions. For this only the accumulated SP are used
        IntelObject attemptObj = intel.getIntelReports().getAttemptObject();
        if(attemptObj != null) {
            int ourSP = intel.getSPStorage(1, attemptObj.getEnemy());
            //+ add eventual bonus
            ourSP += ourSP * intel.getBonus(attemptObj.getType(), 1) / 100;
            executeAttempt(race, ourSP);
        }

        //TODO:
    }
    /**
     * The function removes the points consumed by an intel action on the side of the victim and the agressor
     * @param ourRace
     * @param enemyRace
     * @param isSpy
     * @param type
     * @param isAttempt
     */
    private void deleteConsumedPoints(Major ourRace, Major enemyRace, boolean isSpy, int type, boolean isAttempt) {
        Gdx.app.debug("IntelCalc", "DeleteConsumedPoints() begin...");
        Intelligence ourIntel = ourRace.getEmpire().getIntelligence();
        Intelligence intelEnemy = enemyRace.getEmpire().getIntelligence();

        //read the inner security of the victim
        int enemyInnerSecPoints = intelEnemy.getSecurityPoints() * intelEnemy.getAssignment().getInnerSecurityPercentage() / 100;
        //+ bonus
        enemyInnerSecPoints += enemyInnerSecPoints * intelEnemy.getInnerSecurityBonus() / 100;
        //in storage the bonus is included
        int enemyInnerSecDepot = intelEnemy.getInnerSecurityStorage();
        Gdx.app.debug("intel", String.format("enemies inner security points: %d - enemies inner security depot: %d", enemyInnerSecPoints, enemyInnerSecDepot));

        //now check the generated points of the attacker
        int racePoints = 0;
        int raceDepot = 0;
        if(isSpy && !isAttempt) {
            racePoints = ourIntel.getSecurityPoints() * ourIntel.getAssignment().getGlobalSpyPercentage(enemyRace.getRaceId())
                    * ourIntel.getAssignment().getSpyPercentages(enemyRace.getRaceId(), type) / 10000;
            racePoints += racePoints * ourIntel.getBonus(type, 0) / 100;

            raceDepot = ourIntel.getSPStorage(0, enemyRace.getRaceId()) * ourIntel.getAssignment().getSpyPercentages(enemyRace.getRaceId(), type) / 100;
            raceDepot += raceDepot * ourIntel.getBonus(type, 0) / 100;
         } else if(!isSpy && !isAttempt) {
            racePoints = ourIntel.getSecurityPoints() * ourIntel.getAssignment().getGlobalSabotagePercentage(enemyRace.getRaceId())
                    * ourIntel.getAssignment().getSabotagePercentages(enemyRace.getRaceId(), type) / 10000;
            racePoints += racePoints * ourIntel.getBonus(type, 1) / 100;

            raceDepot = ourIntel.getSPStorage(1, enemyRace.getRaceId()) * ourIntel.getAssignment().getSabotagePercentages(enemyRace.getRaceId(), type) / 100;
            raceDepot += raceDepot * ourIntel.getBonus(type, 1) / 100;
        } else if(isAttempt) {
            raceDepot = ourIntel.getSPStorage(1, enemyRace.getRaceId()) * ourIntel.getAssignment().getSabotagePercentages(enemyRace.getRaceId(), type) / 100;
            raceDepot += raceDepot * ourIntel.getBonus(type, 1) / 100;
        }
        Gdx.app.debug("intel", String.format("racePoints: %d - raceDepot: %d", racePoints, raceDepot));
        //first remove the points from both - first the points which don't come from the storage
        int temp = racePoints + raceDepot - enemyInnerSecPoints;
        if(temp > 0)
            intelEnemy.addInnerSecurityPoints(-temp);

        temp = enemyInnerSecPoints + enemyInnerSecDepot - racePoints;
        if(temp > 0)
            ourIntel.addSPStoragePoints(isSpy == false ? 1 : 0, enemyRace.getRaceId(), -temp);
    }
    /**
     * The function executes an intel attempt
     * @param race
     * @param ourSP
     * @return true if it was successful, false otherwise
     */
    private boolean executeAttempt(Major race, int ourSP) {
        Major responsibleRace = race;
        IntelObject attemptObj = race.getEmpire().getIntelligence().getIntelReports().getAttemptObject();
        if(attemptObj != null) {
            Major enemy = Major.toMajor(manager.getRaceController().getRace(attemptObj.getEnemy()));
            if(enemy == null)
                return false;
            deleteConsumedPoints(race, enemy, false, attemptObj.getType(), true);
            //in case of attempts the points will be reduced a bit by saying here that this is a spy action
            //TODO: if(isSuccess(enemy, ourSP, true, responsibleRace, attemptObj.getType())) {
                //the morale gets worse
                //TODO
            //TODO:}
        }
        return false;//TODO:
    }
}
