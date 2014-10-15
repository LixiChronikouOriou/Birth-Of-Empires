package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum WorkerType {
	NONE(-1, null, ""),
	FOOD_WORKER(0, ResourceTypes.FOOD, "foodSmall"),
	INDUSTRY_WORKER(1, null, "industrySmall"),
	ENERGY_WORKER(2, null, "energySmall"),
	SECURITY_WORKER(3, null, "securitySmall"),
	RESEARCH_WORKER(4, null, "researchSmall"),
	TITAN_WORKER(5, ResourceTypes.TITAN, "titanSmall"),
	DEUTERIUM_WORKER(6, ResourceTypes.DEUTERIUM, "deuteriumSmall"),
	DURANIUM_WORKER(7, ResourceTypes.DURANIUM, "duraniumSmall"),
	CRYSTAL_WORKER(8, ResourceTypes.CRYSTAL, "crystalSmall"),
	IRIDIUM_WORKER(9, ResourceTypes.IRIDIUM, "iridiumSmall"),
	ALL_WORKER(10, null, ""),
	FREE_WORKER(11, null, "");
	private int type;
	private ResourceTypes res;
	private String graphic;
	private static final Map<Integer, WorkerType> intToTypeMap = new HashMap<Integer, WorkerType>();
	private WorkerType(int type, ResourceTypes res, String graphic) {
		this.type = type;
		this.res = res;
		this.graphic = graphic;
	}
	static {
		for(WorkerType wt : WorkerType.values()) {
			intToTypeMap.put(wt.type, wt);
		}
	}
	public int getType() {
		return type;
	}
	public ResourceTypes getResource() {
		return res;
	}
	public String getGraphic() {
		return graphic;
	}
	public static WorkerType fromWorkerType(int i) {
		WorkerType wt = intToTypeMap.get(Integer.valueOf(i));
		return wt;
	}
}
