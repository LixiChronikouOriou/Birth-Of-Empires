package com.blotunga.bote.ships;

public class FireArc {
    private int mountPos; // where is the weapon located on the ship? FRONT, RIGHT, BACK, LEF
    private int angle;  // angle of firing (between 0 and 360 degrees)

    public FireArc() {
        this(0, 90);
    }

    public FireArc(int mountPos, int angle) {
        this.mountPos = mountPos;
        this.angle = angle;
    }

    public int getPosition() {
        return mountPos;
    }

    public int getAngle() {
        return angle;
    }

    public void setValues(int mountPos, int angle) {
        this.mountPos = mountPos;
        this.angle = angle;
    }
}
