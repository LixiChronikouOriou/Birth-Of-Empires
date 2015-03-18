package com.lastquestionsoft.lastquestion.intel;

import java.util.Arrays;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectIntMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.WorkerType;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.starsystem.BuildingInfo;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class IntelCalc {
    private ResourceManager manager;
	private class MajorBox {
		private Major major;
		public MajorBox(Major major) {
			this.major = major;
		}
		public void set(Major major) {
			this.major = major;
		}
		public Major get() {
			return major;
		}
	}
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
     * Function calculates whether an intel action of a race is succesful
     * @param enemyRace
     * @param ourSP
     * @param isSpy
     * @param responsibleBox - Box class that holds the responsible major, thus we can change it's value
     * @param type
     * @return
     */
    private int isSuccess(Major enemyRace, int ourSP, boolean isSpy, MajorBox responsibleBox, int type) {
    	Gdx.app.debug("IntelCalc", "IsSuccess() begin...");
    	int actions = 0;

    	int enemyInnerSec = getCompleteInnerSecPoints(enemyRace);
    	Gdx.app.debug("IntelCalc", String.format("inner security of %s is %d", enemyRace, enemyInnerSec));

    	int agg = responsibleBox.get().getEmpire().getIntelligence().getAggressiveness(isSpy == false ? 1 : 0, enemyRace.getRaceId());
    	Gdx.app.debug("IntelCalc", String.format("intel aggressiveness is %d", agg));
    	agg = 3 - agg; // -> we rotate the values

    	//espionage has higher chances than sabotage
    	int minDiff = 0;
    	if(isSpy) {
    		for(int i = 0; i < 3; i++)
    			minDiff += (int)(Math.random() * 500 * agg) + 1;
    		minDiff /= 3;
    	} else {
    		for(int i = 0; i < 3; i++)
    			minDiff += (int)(Math.random() * 1000 * agg) + 1;
    		minDiff /= 3;
    	}

    	Gdx.app.debug("IntelCalc", String.format("SP of race %s %d > enemies inner security %d + random %d", responsibleBox.get().getRaceId(), ourSP, enemyInnerSec, minDiff));
    	if(ourSP > (enemyInnerSec + minDiff)) {
    		// if we have much more points than the enemy, then more actions can be started
    		actions = ourSP / (enemyInnerSec + minDiff);
    		//if our intel points are twice their inner security points, then we can hide our identity
    		if(!isSpy && ourSP > (2 * enemyInnerSec)) {
    			//if our points are thrice as high hten we can blame others
    			if(ourSP > (3 * enemyInnerSec)) {
    				String responsibleRaceID = responsibleBox.get().getEmpire().getIntelligence().getResponsibleRace();
    				Major responsibleRace = Major.toMajor(manager.getRaceController().getRace(responsibleRaceID));
    				responsibleBox.set(responsibleRace);
    				if(responsibleRace != null) {
    					if(responsibleRaceID.equals(enemyRace.getRaceId()))
    						responsibleBox.set(null);
    					else if(!enemyRace.isRaceContacted(responsibleRaceID))
    						responsibleBox.set(null);
    				}
    			} else
    				responsibleBox.set(null);
    		}
    	} else if((ourSP * agg) < (enemyInnerSec + minDiff) && (int)(Math.random()*2) == 0)
    		createMsg(responsibleBox.get(), enemyRace, type);
    	Gdx.app.debug("IntelCalc", String.format("number of starting intel actions: %d", actions));
    	return actions;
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
    private boolean executeEconomySpy(Major race, Major enemyRace, Major responsibleRace, boolean createText) {
    	//There are two types of espionage in economy, first we can find out their credits, or we can check buildings in a system
    	//1st try: credits
    	if((int)(Math.random()*8) == 0) {
    		int credits = enemyRace.getEmpire().getCredits();
    		EconIntelObject report = new EconIntelObject(race.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), true, credits);
    		if(createText)
    			report.createText(manager, 1, responsibleRace.getRaceId());
    		race.getEmpire().getIntelligence().getIntelReports().addReport(report);
    		return true;
    	}

    	//2nd try: buildings - it's entirely random
    	Array<IntPoint> sectors = new Array<IntPoint>();
    	for(int y = 0; y < manager.getGridSizeY(); y++)
    		for(int x = 0; x < manager.getGridSizeX(); x++)
    			if(manager.getUniverseMap().getStarSystemAt(x, y).getOwnerId().equals(enemyRace.getRaceId()))
    				sectors.add(new IntPoint(x, y));
    	if(sectors.size != 0) {
    		int random = (int)(Math.random() * sectors.size);

    		//with the economy spy we can find out about all buildings except science and espionage - which one we find out about is random, but buildings that need workers have a higher chance
    		if((int)(Math.random() * 4) == 0) { //25% chance of getting info about a building that doesn't requires workers
    			int number = manager.getUniverseMap().getStarSystemAt(sectors.get(random)).getAllBuildings().size;
    			if(number > 0) {
    				int j = 0;
    				for(int i = (int)(Math.random() * number); i < number; i++) {
    					BuildingInfo bi = manager.getBuildingInfo(manager.getUniverseMap().getStarSystemAt(sectors.get(random)).getAllBuildings().get(i).getRunningNumber());
    					if(!bi.getWorker()) {
    						//if the building has no economic related output, it can't be spied on
    						if(!bi.isBarrack() && bi.getResearchPointsProd() == 0 && bi.getGroundDefend() == 0 && bi.getGroundDefendBonus() == 0
    								&& bi.getMilitarySabogateBonus() == 0 && bi.getMilitarySpyBonus() == 0 && bi.getResearchBonus() == 0 && bi.getResearchSabotageBonus() == 0
    								&& bi.getResearchSpyBonus() == 0 && bi.getResistance() == 0 && bi.getScanPower() == 0 && bi.getScanPowerBonus() == 0
    								&& bi.getScanRange() == 0 && bi.getScanRangeBonus() == 0 && bi.getSecurityBonus() == 0 && bi.getShieldPower() == 0
    								&& bi.getShieldPowerBonus() == 0 && bi.getShipDefend() == 0 && bi.getShipDefendBonus() == 0 && bi.getShipTraining() == 0
    								&& !bi.isShipYard() && bi.getSecurityPointsProd() == 0 && bi.getTroopTraining() == 0) {
    							int id = bi.getRunningNumber();
    							int n = manager.getUniverseMap().getStarSystemAt(sectors.get(random)).getNumberofBuilding(id);
    							EconIntelObject report = new EconIntelObject(race.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), true, sectors.get(random), id, n);
    							if(createText)
    								report.createText(manager, 0, responsibleRace.getRaceId());
    							race.getEmpire().getIntelligence().getIntelReports().addReport(report);
    							return true;
    						}
    					}
    					if(i == number - 1)
    						i = 0;
    					j++;
    					if(j == number)
    						break;
    				}
    			}

    		}
    		//otherwise get info about worker buildings
    		int buildingTypes[] = new int[WorkerType.IRIDIUM_WORKER.getType() + 1];
    		Arrays.fill(buildingTypes, 0);
    		int start = (int)(Math.random() * (WorkerType.IRIDIUM_WORKER.getType() + 1));
    		int j = 0;
    		for(int i = start; i <= WorkerType.IRIDIUM_WORKER.getType(); i++) {
    			if(i != WorkerType.SECURITY_WORKER.getType() && i != WorkerType.RESEARCH_WORKER.getType()) {
    				WorkerType worker = WorkerType.fromWorkerType(i);
    				buildingTypes[i] = manager.getUniverseMap().getStarSystemAt(sectors.get(random)).getNumberOfWorkBuildings(worker, 0);
    				if(buildingTypes[i] > 0) {
    					start = i;
    					break;
    				}
    			}
    			if(i == WorkerType.IRIDIUM_WORKER.getType())
    				i = WorkerType.FOOD_WORKER.getType();
    			j++;
    			if(j == WorkerType.IRIDIUM_WORKER.getType())
    				break;
    		}
    		if(buildingTypes[start] > 0) {
    			WorkerType worker = WorkerType.fromWorkerType(start);
    			EconIntelObject report = new EconIntelObject(race.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), true, sectors.get(random),
    					manager.getUniverseMap().getStarSystemAt(sectors.get(random)).getNumberOfWorkBuildings(worker, 1), buildingTypes[start]);
    			if(createText)
    				report.createText(manager, 0, responsibleRace.getRaceId());
    			race.getEmpire().getIntelligence().getIntelReports().addReport(report);
    			return true;
    		}
    	}
    	return false;
    }
    /**
     * The function executes an economic sabotage action
     * @param race
     * @param enemyRace
     * @param responsibleRace
     * @param reportNumber - number of the object on which the action is executed on
     * @return
     */
    private boolean executeEconomySabotage(Major race, Major enemyRace, Major responsibleRace, int reportNumber) {
    	//The corresponding action is executed. This will generate an intel report.
    	//To make it faster, text generation won't happen here. As soon as the report is there the action will be generated from it.
    	//After this the old report is removed and a new one will replace it
    	int oldReportNumber = reportNumber;
    	int newReportNumber = oldReportNumber + 1;
    	IntelReports intelReports = race.getEmpire().getIntelligence().getIntelReports();
    	if(reportNumber == -1) {
    		oldReportNumber = intelReports.getNumberOfReports();
    		executeEconomySpy(race, enemyRace, responsibleRace, false);
    		newReportNumber = intelReports.getNumberOfReports();
    	}
    	//if the espionage action was successful, then this can be turned into a sabotage action
    	if(newReportNumber > oldReportNumber) {
    		EconIntelObject report = (EconIntelObject)intelReports.getReport(oldReportNumber);
    		int credits = report.getCredits()/2;
    		//1st possibility: steal credits
    		if(credits > 0) {
    			credits = (int)(Math.random()*credits) + 1;
    			race.getEmpire().setCredits(credits);
    			enemyRace.getEmpire().setCredits(-credits);
    			intelReports.removeReport(oldReportNumber);
    			report = new EconIntelObject(race.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), false, credits);
    			report.createText(manager, 1, responsibleRace.getRaceId());
    			intelReports.addReport(report);
    			enemyRace.getEmpire().getIntelligence().getIntelReports().addReport(new EconIntelObject(report));
    			return true;
    		}
    		//2nd possibility: destroy buildings/kill population
    		int buildings = report.getNumber();
    		if(buildings > 0) {
				IntPoint coord = report.getCoord();
				StarSystem ss = manager.getUniverseMap().getStarSystemAt(coord);
    			//16.6% chance to poison food supply - which kills people
    			if((int)(Math.random()*6) == 0) {
    				int currentHabs = (int)ss.getCurrentInhabitants();
    				currentHabs /= 2;
    				if(currentHabs > 0) {
    					currentHabs = (int)(Math.random() * currentHabs) + 1;
    					intelReports.removeReport(oldReportNumber);
    					report = new EconIntelObject(race.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), false, coord, 0, currentHabs);
    					ss.letPlanetsShrink(-(float)currentHabs);
    					report.createText(manager, 2, responsibleRace.getRaceId());
    					intelReports.addReport(report);
    					enemyRace.getEmpire().getIntelligence().getIntelReports().addReport(new EconIntelObject(report));
    					return true;
    				}
    			}
    			//maxium half of the buildings can be destroyed in one attempt
    			buildings /= 2;
    			if(buildings == 0) //at least one should be destoyed
    				buildings++;
    			buildings = (int)(Math.random() * buildings) + 1;
    			int id = report.getID();
    			//now destroy the building in the system
    			int destoyed = 0;
    			for(int i = 0; i < ss.getAllBuildings().size; i++)
    				if(ss.getAllBuildings().get(i).getRunningNumber() == id) {
    					ss.getAllBuildings().removeIndex(i--);
    					destoyed++;
    					buildings--;
    					if(buildings == 0)
    						break;
    				}

    			if(destoyed > 0) {
    				intelReports.removeReport(oldReportNumber);
    				report = new EconIntelObject(race.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), false, coord, id, destoyed);
    				report.createText(manager, 0, responsibleRace.getRaceId());
    				intelReports.addReport(report);
    				enemyRace.getEmpire().getIntelligence().getIntelReports().addReport(new EconIntelObject(report));
    				return true;
    			}
    		}
    		intelReports.removeReport(oldReportNumber);
    	}
    	return false;
    }
    /**
     * The function creates a report that says that an intel attempt was made on a race
     * @param responsibleRace
     * @param enemyRace
     * @param type - type of the action - 0 == economy, 1 == science, 2 == military, 3 == dipolomacy
     */
    private void createMsg(Major responsibleRace, Major enemyRace, int type) {
		FileHandle handle = Gdx.files.internal("data/races/majorintel.txt");
		String content = handle.readString();
		String[] input = content.split("\n");
		if(input.length != 0) {
			int startPos = 0;
			while(startPos < input.length) {
				String line = input[startPos++].trim();
				if(line.startsWith(enemyRace.getRaceId())) {
					String[] lineContent = line.split(":");
					if(lineContent.length == 2) {
						String text = lineContent[1].trim();
						String s = responsibleRace.getEmpireNameWithAssignedArticle();
						text = text.replace("$race$", s);
						IntelObject report = null;
						switch(type) {
							case 0:
								report = new EconIntelObject(responsibleRace.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), true, 0);
								break;
							case 1:
								report = new ScienceIntelObject(responsibleRace.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), true, 0);
								break;
							case 2:
								report = new MilitaryIntelObject(responsibleRace.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), true, new IntPoint(), 0, 0, false, false, false);
								break;
							case 3:
								report = new DiplomacyIntelObject(responsibleRace.getRaceId(), enemyRace.getRaceId(), manager.getCurrentRound(), true, new IntPoint());
								break;
						}
						if(report != null) {
							report.setEnemyDesc(text);
							enemyRace.getEmpire().getIntelligence().getIntelReports().addReport(report);
						}
					} else
						Gdx.app.error("IntelCalc", "Error reading majorintel.txt");
				}
			}
		}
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
            MajorBox responsibleBox = new MajorBox(responsibleRace);
            if(isSuccess(enemy, ourSP, true, responsibleBox, attemptObj.getType()) != 0) {
                //the morale gets worse
            	responsibleRace = responsibleBox.get();
            	if(responsibleRace != null)
            		enemy.setRelation(responsibleRace.getRaceId(), -(int)(Math.random()*10));
            	//if the attempt was successful, then the report has to be removed
            	for(int i = 0; i < race.getEmpire().getIntelligence().getIntelReports().getNumberOfReports(); i++) {
            		IntelObject intelObj = race.getEmpire().getIntelligence().getIntelReports().getReport(i);
            		if(intelObj.isSpy())
            			if(intelObj.getRound() == attemptObj.getRound())
            				if(intelObj.getEnemy().equals(attemptObj.getEnemy()))
            					if(intelObj.getType() == attemptObj.getType())
            						if(intelObj.getOwnerDesc().equals(attemptObj.getOwnerDesc())) {
            							boolean returnValue = false;
            							switch(attemptObj.getType()) {
	            							case 0:
	            								returnValue = executeEconomySabotage(race, enemy, responsibleRace, i);
	            								break;
	            								//TODO
            							}
            							intelObj = null;
            							race.getEmpire().getIntelligence().getIntelReports().removeAttemptObject();
            							return returnValue;
            						}
            	}
            }
        }
        race.getEmpire().getIntelligence().getIntelReports().removeAttemptObject();
        return false;
    }
    /**
     * The function returns the current inner security points of an empire
     * @param enemyRace
     * @return
     */
    private int getCompleteInnerSecPoints(Major enemyRace) {
    	Intelligence intel = enemyRace.getEmpire().getIntelligence();

    	//the storage of inner SP + produced SP * percentage + bonus on inner sec + percentage
    	int enemyInnerSec = intel.getSecurityPoints() * intel.getAssignment().getInnerSecurityPercentage() / 100;
    	// + bonus on the inner security (it can be also negative)
    	enemyInnerSec += enemyInnerSec * intel.getInnerSecurityBonus()/100;
    	// + percentage
    	enemyInnerSec += intel.getAssignment().getInnerSecurityPercentage();
    	// + storage (contains the bonus)
    	enemyInnerSec += intel.getInnerSecurityStorage();

    	return Math.max(0, enemyInnerSec);
    }
}
