package com.blotunga.bote.ships;

/**
 * @author dragon
 * @version 1
 */
public class Shield {
    private int shieldType;
    private int maxShield;
    private int currentShield;
    private boolean regenerative;

    public Shield() {
        shieldType = -1;
        maxShield = 0;
        currentShield = 0;
        regenerative = false;
    }

    public Shield(Shield oldShield) {
        shieldType = oldShield.shieldType;
        maxShield = oldShield.maxShield;
        currentShield = oldShield.currentShield;
        regenerative = oldShield.regenerative;
    }

    public int getShieldType() {
        return shieldType;
    }

    public int getMaxShield() {
        return maxShield;
    }

    public int getCurrentShield() {
        return currentShield;
    }

    public boolean isRegenerative() {
        return regenerative;
    }

    public void setCurrentShield(int newCurrentShield) {
        if (newCurrentShield < 0)
            currentShield = 0;
        else if (newCurrentShield > currentShield)
            currentShield = 0;
        else
            currentShield = newCurrentShield;
    }

    public void modifyShield(int maxShield, int shieldType, boolean regenerative) {
        this.shieldType = shieldType;
        this.maxShield = maxShield;
        this.currentShield = maxShield;
        this.regenerative = regenerative;
    }

    public void rechargeShields() {
        rechargeShields(1);
    }

    /**
     * This function recharges the shields in accordance with their tpye.
     * @param multi
     */
    public void rechargeShields(int multi) {
        int maxRecharge = maxShield - currentShield;
        int recharge = multi * (int) (Math.max(maxShield * 0.001f, 1) * shieldType);
        if (recharge > maxRecharge)
            recharge = maxRecharge;
        currentShield += recharge;
    }
}
