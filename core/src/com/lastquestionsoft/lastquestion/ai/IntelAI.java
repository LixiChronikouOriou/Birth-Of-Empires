package com.lastquestionsoft.lastquestion.ai;

import com.badlogic.gdx.utils.ObjectIntMap;
import com.lastquestionsoft.lastquestion.ResourceManager;

public class IntelAI {
	private ObjectIntMap<String> intelPrio;
	public IntelAI() {
		intelPrio = new ObjectIntMap<String>();
	}
	public void reset() {
		intelPrio.clear();
	}
	public int getIntelPrio(String race) {
		return intelPrio.get(race, 0);
	}
	public void calcIntelligence(ResourceManager manager) {
		//TOOD:
	}
}
