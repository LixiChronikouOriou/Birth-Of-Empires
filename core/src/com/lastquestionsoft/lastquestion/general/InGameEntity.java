package com.lastquestionsoft.lastquestion.general;

import com.badlogic.gdx.math.Vector2;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.races.Race;


public class InGameEntity {
	protected String name;
	protected String description;
	protected Vector2 coordinates;
	protected Race owner;
	protected ResourceManager resourceManager;

	public InGameEntity(ResourceManager res){
		this(-1, -1, res);
	}
	public InGameEntity(float x, float y, ResourceManager res) {
		resourceManager = res;
		coordinates = new Vector2(x, y);
		reset();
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
	public String getOwnerId(){
		return owner.getRaceId();
	}
	protected void setOwner(String id) {
		this.owner = resourceManager.getRaceController().getRace(id);
	}
	public void setName(String name) {
		this.name = name;
	}
	public void setCoordinates(Vector2 coordinates) {
		this.coordinates = coordinates;
	}
	protected void reset() {
		name = "";
		description = "";
		owner = null;
	}
}
