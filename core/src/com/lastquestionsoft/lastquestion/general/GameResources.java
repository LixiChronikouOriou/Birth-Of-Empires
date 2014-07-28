package com.lastquestionsoft.lastquestion.general;

import com.lastquestionsoft.lastquestion.constants.GameConstants;

/**
 * @author dragon
 *
 */
public class GameResources {
	public int food;
	public int titan;
	public int deuterium;
	public int duranium;
	public int crystal;
	public int iridium;
	public int deritium;

	public GameResources() {
		reset();
	}
	public GameResources(int food, int titan, int deuterium, int duranium,
			int crystal, int iridium, int deritium) {
		this.food = food;
		this.titan = titan;
		this.deuterium = deuterium;
		this.duranium = duranium;
		this.crystal = crystal;
		this.iridium = iridium;
		this.deritium = deritium;
	}

	/**
	 * Caps the resources to the maximum values
	 */
	public void cap() {
		if (food > GameConstants.MAX_FOOD_STORE) {
			food = GameConstants.MAX_FOOD_STORE;
		}
		if (titan > GameConstants.MAX_RES_STORE) {
			titan = GameConstants.MAX_RES_STORE;
		}
		if (deuterium > GameConstants.MAX_RES_STORE) {
			deuterium = GameConstants.MAX_RES_STORE;
		}
		if (duranium > GameConstants.MAX_RES_STORE) {
			duranium = GameConstants.MAX_RES_STORE;
		}
		if (crystal > GameConstants.MAX_RES_STORE) {
			crystal = GameConstants.MAX_RES_STORE;
		}
		if (iridium > GameConstants.MAX_RES_STORE) {
			iridium = GameConstants.MAX_RES_STORE;
		}
		if (deritium > GameConstants.MAX_DERITIUM_STORE) {
			deritium = GameConstants.MAX_DERITIUM_STORE;
		}
	}
	public void reset() {
		this.food = 1000;
		this.titan = 0;
		this.deuterium = 0;
		this.duranium = 0;
		this.crystal = 0;
		this.iridium = 0;
		this.deritium = 0;
	}
	public void multiply(double factor) {
		this.food *= factor;
		this.titan *= factor;
		this.deuterium *= factor;
		this.duranium *= factor;
		this.crystal *= factor;
		this.iridium *= factor;
		this.deritium *= factor;
	}
	public void add(GameResources res) {
		this.food += res.food;
		this.titan += res.titan;
		this.deuterium += res.deuterium;
		this.duranium += res.duranium;
		this.crystal += res.crystal;
		this.iridium += res.iridium;
		this.deritium += res.deritium;
	}
}
