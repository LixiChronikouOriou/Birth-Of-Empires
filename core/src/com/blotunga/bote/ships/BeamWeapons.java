package com.blotunga.bote.ships;

/**
 * @author dragon
 * @version 1
 */
public class BeamWeapons {
    private String beamName;	// name of the beam
    private int beamPower;		// power of the beam
    private int beamType;		// type of the beam
    private int beamNumber;		// number of beam systems
    private int shootNumber;	// how many rays are shot per shot from the beam system
    private int bonus;			// bonus of the beam through the firing system (canon, array etc)
    private int beamLength;		// length of beam
    private int rechargeTime;	// time to recharge after firing
    private boolean piercing;	// pierces shields, except regenerating ones
    private boolean modulating; // modulating beam -> always 50% of the damage hits hull
    private FireArc fireArc;	// firing angle and mount point of the weapon

    public BeamWeapons() {
        beamName = "";
        beamPower = 0;
        beamType = -1;
        beamNumber = 0;
        shootNumber = 0;
        bonus = 0;
        beamLength = 0;
        rechargeTime = 0;
        piercing = false;
        modulating = false;
        fireArc = new FireArc();
    }

    public BeamWeapons(BeamWeapons oldBeam) {
        beamName = oldBeam.beamName;
        beamPower = oldBeam.beamPower;
        beamType = oldBeam.beamType;
        beamNumber = oldBeam.beamNumber;
        shootNumber = oldBeam.shootNumber;
        bonus = oldBeam.bonus;
        beamLength = oldBeam.beamLength;
        rechargeTime = oldBeam.rechargeTime;
        piercing = oldBeam.piercing;
        modulating = oldBeam.modulating;
        fireArc = new FireArc(oldBeam.getFireArc().getPosition(), oldBeam.getFireArc().getAngle());
    }

    public String getBeamName() {
        return beamName;
    }

    public int getBeamPower() {
        return beamPower;
    }

    public int getBeamType() {
        return beamType;
    }

    public int getBeamNumber() {
        return beamNumber;
    }

    public int getShootNumber() {
        return shootNumber;
    }

    public int getBonus() {
        return bonus;
    }

    public int getBeamLength() {
        return beamLength;
    }

    public int getRechargeTime() {
        return rechargeTime;
    }

    public boolean isPiercing() {
        return piercing;
    }

    public boolean isModulating() {
        return modulating;
    }

    public FireArc getFireArc() {
        return fireArc;
    }

    public void setBeamPower(int power) {
        beamPower = power;
    }

    public void setRechargeTime(int time) {
        rechargeTime = time;
    }

    public void modifyBeamWeapon(int beamType, int beamPower, int beamNumber, String beamName, boolean modulating,
            boolean pierdcing, int bonus, int beamLength, int rechargeTime, int shootNumber) {
        this.beamName = beamName;
        this.beamPower = beamPower;
        this.beamType = beamType;
        this.beamNumber = beamNumber;
        this.shootNumber = shootNumber;
        this.bonus = bonus;
        this.beamLength = beamLength;
        this.rechargeTime = rechargeTime;
        this.piercing = pierdcing;
        this.modulating = modulating;
    }

}
