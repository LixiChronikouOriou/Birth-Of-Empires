package com.lastquestionsoft.lastquestion.starsystem;

import java.util.HashSet;

import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.constants.WorkerType;

public class SystemManager {
	final static int max_priority = 40;
	final static int min_priority = 0;

	final static int max_min_morale = 200;
	final static int min_min_morale = 0;
	final static int max_min_morale_prod = 8;
	final static int min_min_morale_prod = -8;

	private boolean active;
	private boolean safeMorale;
	private boolean maxIndustry;
	private boolean neglectFood;
	private int minMorale;
	private int minMoraleProd;
	private boolean bombWarning;
	private boolean onOffline;
	ObjectMap<WorkerType, Integer> priorityMap; //min_priority + 1 till max_priority each, borders included
	HashSet<Integer> ignoredBuildings;
	//TODO implement
}
