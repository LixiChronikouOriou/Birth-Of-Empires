package com.lastquestionsoft.lastquestion.ships;

public class FireArc {
	private short mountPos; // where is the weapon located on the ship? FRONT, RIGHT, BACK, LEF
	private short angle;  // angle of firing (between 0 and 360 degrees)

	public FireArc() {
		this((short)0, (short)90);
	}
	public FireArc(short mountPos, short angle) {
		this.mountPos = mountPos;
		this.angle = angle;
	}
	public int getPosition() {
		return mountPos;
	}
	public int getAngle() {
		return angle;
	}
	public void setValues(short mountPos, short angle) {
		this.mountPos = mountPos;
		this.angle = angle;
	}
}
