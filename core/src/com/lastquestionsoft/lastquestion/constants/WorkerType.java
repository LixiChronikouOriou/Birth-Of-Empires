package com.lastquestionsoft.lastquestion.constants;

public enum WorkerType {
	NONE(-1),
	FOOD_WORKER(0),
	INDUSTRY_WORKER(1),
	ENERGY_WORKER(2),
	SECURITY_WORKER(3),
	RESEARCH_WORKER(4),
	TITAN_WORKER(5),
	DEUTERIUM_WORKER(6),
	DURANIUM_WORKER(7),
	CRYSTAL_WORKER(8),
	IRIDIUM_WORKER(9),
	ALL_WORKER(10),
	FREE_WORKER(11);
	private int type;
	private WorkerType(int type) {
		this.type = type;
	}
	public int getType() {
		return type;
	}
}
