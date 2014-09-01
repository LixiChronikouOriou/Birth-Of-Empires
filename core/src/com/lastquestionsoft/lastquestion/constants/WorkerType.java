package com.lastquestionsoft.lastquestion.constants;

import java.util.HashMap;
import java.util.Map;

public enum WorkerType {
	NONE(-1, null),
	FOOD_WORKER(0, ResourceTypes.FOOD),
	INDUSTRY_WORKER(1, null),
	ENERGY_WORKER(2, null),
	SECURITY_WORKER(3, null),
	RESEARCH_WORKER(4, null),
	TITAN_WORKER(5, ResourceTypes.TITAN),
	DEUTERIUM_WORKER(6, ResourceTypes.DEUTERIUM),
	DURANIUM_WORKER(7, ResourceTypes.DURANIUM),
	CRYSTAL_WORKER(8, ResourceTypes.CRYSTAL),
	IRIDIUM_WORKER(9, ResourceTypes.IRIDIUM),
	ALL_WORKER(10, null),
	FREE_WORKER(11, null);
	private int type;
	private ResourceTypes res;
	private static final Map<Integer, WorkerType> intToTypeMap = new HashMap<Integer, WorkerType>();
	private WorkerType(int type, ResourceTypes res) {
		this.type = type;
		this.res = res;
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
	public static WorkerType fromWorkerType(int i) {
		WorkerType wt = intToTypeMap.get(Integer.valueOf(i));
		return wt;
	}
}
