package com.lastquestionsoft.lastquestion.races;

import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.RaceProperty;
import com.lastquestionsoft.lastquestion.general.InGameEntity;
import com.lastquestionsoft.lastquestion.general.StringDB;

public class Race extends InGameEntity {
	public enum RaceType {
		RACE_TYPE_MAJOR(0),
		RACE_TYPE_MINOR(1),
		RACE_TYPE_ALIEN(2);

		int type;
		RaceType(int type) {
			this.type  = type;
		}
	}

	private enum RaceProperties {
		RACE_AGRARIAN(1),
		RACE_FINANCIAL(2),
		RACE_HOSTILE(4),
		RACE_INDUSTRIAL(8),
		RACE_PACIFIST(16),
		RACE_PRODUCER(32),
		RACE_SCIENTIFIC(64),
		RACE_SECRET(128),
		RACE_SNEAKY(256),
		RACE_SOLOING(512),
		RACE_WARLIKE(1024);

		private int type;
		private RaceProperties(int type) {
			this.type = type;
		}
		public int getType() {
			return type;
		}
	}

	protected String raceID; ///<!!! ID of the race
	protected String homeSystem; ///<!!! name of the home system
	protected String nameArticle; ///<!!! article of race name
	protected RaceType raceType; ///<!!! type of race (Major, Minor, Alien)
	protected int property; ///<!!! race properties
	protected int shipNumber; ///<!!! shows what types of ships should be used
	protected int buildingNumber; ///<!!! shows what types of buildings should be used
	protected int moralNumber; ///<!!! shows what type of moral values should be used
	protected int specialAbility; ///< special abilities of the race

	protected ObjectMap<String, Byte> relations; ///< map of relations (Race name, value of relation)
	protected ObjectMap<String, DiplomaticAgreement> agreements; ///< status with other races
	protected Set<String> inContact; ///< race knows other race

	//TODO: diplomatic messages

	protected String graphicFile; ///< name of the graphic storage

	//TODO: AI
	private boolean deleted;

	public Race(RaceType type) {
		this.raceType = type;
		raceID = "";
		homeSystem = "";
		nameArticle = "";
		property = 0;
		shipNumber = 0;
		buildingNumber = 0;
		moralNumber = 0;
		specialAbility = 0;
		relations = new ObjectMap<String, Byte>();
		agreements = new ObjectMap<String, DiplomaticAgreement>();
		inContact = new HashSet<String>();
		deleted = false;
	}
	public String getRaceId() {
		return raceID;
	}
	/**
	 * Function returns whether an another race was contacted
	 * @param raceID is the ID of the other race
	 * @return true if the contact exists
	 */
	public boolean isRaceContacted(String raceID) {
		return inContact.contains(raceID);
	}
	/**
	 * Function to find out race properties
	 * @param prop property
	 * @return true if the race has the property otherwise false
	 */
	public boolean isRaceProperty(RaceProperty prop) {
		switch(prop) {
			case AGRARIAN:		return (property & RaceProperties.RACE_AGRARIAN.getType()) != 0;
			case FINANCIAL:		return (property & RaceProperties.RACE_FINANCIAL.getType()) != 0;
			case HOSTILE:		return (property & RaceProperties.RACE_HOSTILE.getType()) != 0;
			case INDUSTRIAL:	return (property & RaceProperties.RACE_INDUSTRIAL.getType()) != 0;
			case PACIFIST:		return (property & RaceProperties.RACE_PACIFIST.getType()) != 0;
			case PRODUCER:		return (property & RaceProperties.RACE_PRODUCER.getType()) != 0;
			case SCIENTIFIC:	return (property & RaceProperties.RACE_SCIENTIFIC.getType()) != 0;
			case SECRET:		return (property & RaceProperties.RACE_SECRET.getType()) != 0;
			case SNEAKY:		return (property & RaceProperties.RACE_SNEAKY.getType()) != 0;
			case SOLOING:		return (property & RaceProperties.RACE_SOLOING.getType()) != 0;
			case WARLIKE:		return (property & RaceProperties.RACE_WARLIKE.getType()) != 0;
		default:
			break;
		}
		return false;
	}
	public String getHomeSystemName() {
		return homeSystem;
	}
	public String getRaceNameWithArticle() {
		return nameArticle + " " + name;
	}
	public RaceType getType() {
		return raceType;
	}
	public boolean isMajor() {
		return raceType == RaceType.RACE_TYPE_MAJOR;
	}
	public boolean isMinor() {
		return raceType == RaceType.RACE_TYPE_MINOR || raceType == RaceType.RACE_TYPE_ALIEN;
	}
	/**
	 * Function returns whether a race an alien one is. Alien races have no homesystems
	 * @return true if it's an alien race
	 */
	public boolean isAlien() {
		return raceType == RaceType.RACE_TYPE_ALIEN;
	}
	/**
	 * Returns the number which is mapped to this race
	 * @return race specific number
	 */
	public int getShipNumber() {
		return shipNumber;
	}
	/**
	 * Returns the number which is mapped to this race
	 * @return race specific number
	 */
	public int getBuildingNumber(){
		return buildingNumber;
	}
	/**
	 * Returns the number which is mapped to this race
	 * @return race specific number
	 */
	public int getRaceMoralNumber() {
		return moralNumber;
	}
	/**
	 * Function returns the relation value to another race
	 * @param otherRaceID second race
	 * @return value of relation (0-100)
	 */
	public byte getRelation(String otherRaceID){
		if(relations.containsKey(otherRaceID))
			return relations.get(otherRaceID);
		else
			return 0;
	}
	/**
	 * Function set the relationship to a second race
	 * @param otherRaceID ID of the race with whom the relationship should be altered
	 * @param add value which should be added to the old relation
	 */
	public void setRelation(String otherRaceID, short add) {
		int relation = relations.get(otherRaceID, (byte)0) + add;
		if(relation > 100)
			relation = 100;
		else if (relation < 0)
			relation = 0;

		if(relation == 0)
			relations.remove(otherRaceID);
		else
			relations.put(otherRaceID,  ((byte)relation));
	}
	/**
	 * Returns the diplomatic status to other races
	 * @param otherRaceID id of the other race
	 * @return type of agreement (in the range of -5 to 6)
	 */
	public DiplomaticAgreement getAgreement(String otherRaceID) {
		if(agreements.containsKey(otherRaceID))
			return agreements.get(otherRaceID);
		else
			return DiplomaticAgreement.NONE;
	}
	/**
	 * Returns the race specific graphic file name including extension
	 * @return name of the graphic file
	 */
	public String getGraphicFileName() {
		return graphicFile;
	}
	public Array<String> getPropertiesAsStrings() {
		Array<String> properties = new Array<String>();
		if(isRaceProperty(RaceProperty.FINANCIAL))
			properties.add(StringDB.getString("FINANCIAL"));

		return properties;
	}

	//TODO: DiplomacyInfo stuff

	/**
	 * Sets a race property
	 * @param prop
	 * @param is true to set, false to unset
	 */
	public void setRaceProperty(RaceProperty prop, boolean is) {
		switch(prop) {
			case NOTHING_SPECIAL: if(is) property = 0;
			break;
			case AGRARIAN:		property = GameConstants.setAttributes(is, RaceProperties.RACE_AGRARIAN.getType(), property);
			break;
			case FINANCIAL:		property = GameConstants.setAttributes(is, RaceProperties.RACE_FINANCIAL.getType(), property);
			break;
			case HOSTILE:		property = GameConstants.setAttributes(is, RaceProperties.RACE_HOSTILE.getType(), property);
			break;
			case INDUSTRIAL:	property = GameConstants.setAttributes(is, RaceProperties.RACE_INDUSTRIAL.getType(), property);
			break;
			case PACIFIST:		property = GameConstants.setAttributes(is, RaceProperties.RACE_PACIFIST.getType(), property);
			break;
			case PRODUCER:		property = GameConstants.setAttributes(is, RaceProperties.RACE_PRODUCER.getType(), property);
			break;
			case SCIENTIFIC:	property = GameConstants.setAttributes(is, RaceProperties.RACE_SCIENTIFIC.getType(), property);
			break;
			case SECRET:		property = GameConstants.setAttributes(is, RaceProperties.RACE_SECRET.getType(), property);
			break;
			case SNEAKY:		property = GameConstants.setAttributes(is, RaceProperties.RACE_SNEAKY.getType(), property);
			break;
			case SOLOING:		property = GameConstants.setAttributes(is, RaceProperties.RACE_SOLOING.getType(), property);
			break;
			case WARLIKE:		property = GameConstants.setAttributes(is, RaceProperties.RACE_WARLIKE.getType(), property);
			break;
		}
	}

}
