package com.lastquestionsoft.lastquestion.general;

import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.utils.IntPoint;


public class InGameEntity {
	protected String name;
	protected String description;
	protected IntPoint coordinates;
	protected Race owner;
	protected ResourceManager resourceManager;

	public InGameEntity(ResourceManager res){
		this(-1, -1, res);
	}
	public InGameEntity(int x, int y, ResourceManager res) {
		resourceManager = res;
		name = "";
		description = "";
		owner = null;
		coordinates = new IntPoint(x, y);
	}
	public String getName() {
		return name;
	}
	public IntPoint getCoordinates() {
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
	public void setCoordinates(IntPoint coordinates) {
		this.coordinates = coordinates;
	}
	protected void reset() {
		name = "";
		description = "";
		owner = null;
	}
}
