package com.lastquestionsoft.lastquestion.constants;

public enum ShipOrder {
	NONE(-1),
	AVOID(0),
	ATTACK(1),
	ENCLOAK(2),
	ATTACK_SYSTEM(3),
	RAID_SYSTEM(4),
	BLOCKADE_SYSTEM(5),
	DESTROY_SHIP(6),
	COLONIZE(7),
	TERRAFORM(8),
	BUILD_OUTPOST(9),
	BUILD_STARBASE(10),
	ASSIGN_FLAGSHIP(11),
	CREATE_FLEET(12),
	TRANSPORT(13),
	FOLLOW_SHIP(14),
	TRAIN_SHIP(15),
	WAIT_SHIP_ORDER(16),
	SENTRY_SHIP_ORDER(17),
	REPAIR(18),
	DECLOAK(19),
	CANCEL(20),
	IMPROVE_SHIELDS(21),
	UPGRADE_OUTPOST(22),
	UPGRADE_STARBASE(23),
	EXTRACT_DEUTERIUM(24);

	private int type;
	ShipOrder(int type) {
		this.type = type;
	}
	public int getType() {
		return type;
	}
}
