package com.lastquestionsoft.lastquestion.general;

import com.badlogic.gdx.math.Vector2;
import com.lastquestionsoft.lastquestion.races.Race;


public class InGameEntity {
	protected String name;
	protected String description;
	protected Vector2 coordinates;
	protected Race owner;

	public InGameEntity(){
		this(-1, -1);
	}
	public InGameEntity(float x, float y) {
		coordinates = new Vector2(x, y);
		name = "";
		description = "";
		owner = null;
	}
	public String getName() {
		return name;
	}
	public Vector2 getCoordinates() {
		return coordinates;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public Race getOwner() {
		return owner;
	}
	protected void setOwner(Race owner) {
		this.owner = owner;
	}
	public void setName(String name) {
		this.name = name;
	}
	public void setCoordinates(Vector2 coordinates) {
		this.coordinates = coordinates;
	}
}
