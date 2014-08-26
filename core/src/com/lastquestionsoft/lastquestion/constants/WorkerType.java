package com.lastquestionsoft.lastquestion.constants;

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
	private WorkerType(int type, ResourceTypes res) {
		this.type = type;
		this.res = res;
	}
	public int getType() {
		return type;
	}
	public ResourceTypes getResource() {
		return res;
	}
}
