package com.blotunga.bote.ships;

/**
 * @author dragon
 * @version 1.1
 */
public class TorpedoWeapons {
    private int torpedoType;			// type of torpedo
    private int number;					// number of weapons fired per second or turn
    private int tubeFirerate;			// at which rate per second can we fire "number" of torpedoes
    private int numberOfTubes;			// number of tubes
    private int accuracy;				// accuracy of the torpedo
    private String tubeName;			// name of the weapons tube
    private boolean onlyMicroPhoton;	// can the weapon fire only micro photon torpedoes?
    private FireArc fireArc;			// firing angle and mount point of the weapon

    public TorpedoWeapons() {
        torpedoType = 0;
        number = 0;
        tubeFirerate = 0;
        numberOfTubes = 0;
        accuracy = 0;
        tubeName = "";
        onlyMicroPhoton = false;
        fireArc = new FireArc();
    }

    public TorpedoWeapons(TorpedoWeapons oldTorpedo) {
        torpedoType = oldTorpedo.torpedoType;
        number = oldTorpedo.number;
        tubeFirerate = oldTorpedo.tubeFirerate;
        numberOfTubes = oldTorpedo.numberOfTubes;
        accuracy = oldTorpedo.accuracy;
        tubeName = oldTorpedo.tubeName;
        onlyMicroPhoton = oldTorpedo.onlyMicroPhoton;
        fireArc = new FireArc(oldTorpedo.getFireArc().getPosition(), oldTorpedo.getFireArc().getAngle());
    }

    public String getTubeName() {
        return tubeName;
    }

    public int getNumber() {
        return number;
    }

    public int getTubeFirerate() {
        return tubeFirerate;
    }

    public int getNumberOfTubes() {
        return numberOfTubes;
    }

    public int getAccuracy() {
        return accuracy;
    }

    public boolean isOnlyMicroPhoton() {
        return onlyMicroPhoton;
    }

    public FireArc getFireArc() {
        return fireArc;
    }

    public int getTorpedoType() {
        return torpedoType;
    }

    public String getTorpedoName() {
        return TorpedoInfo.getName(torpedoType);
    }

    public int getTorpedoPower() {
        return TorpedoInfo.getPower(torpedoType);
    }

    public void setAccuracy(int accuracy) {
        this.accuracy = accuracy;
    }

    public void setTubeFirerate(int rate) {
        tubeFirerate = rate;
    }

    public void modifyTorpedoWeapon(int torpedoType, int number, int tubeFirerate, int numberOfTubes, String tubeName,
            boolean onlyMicroPhoton, int accuracy) {
        this.torpedoType = torpedoType;
        this.number = number;
        this.tubeFirerate = tubeFirerate;
        this.numberOfTubes = numberOfTubes;
        this.tubeName = tubeName;
        this.onlyMicroPhoton = onlyMicroPhoton;
        this.accuracy = accuracy;
    }
}
