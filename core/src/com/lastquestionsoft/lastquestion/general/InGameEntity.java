package com.lastquestionsoft.lastquestion.general;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.KryoSerializable;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.utils.IntPoint;


public class InGameEntity implements KryoSerializable {
	protected String name;
	protected String description;
	protected IntPoint coordinates;
	protected String ownerID;
	protected ResourceManager resourceManager;

	public InGameEntity(InGameEntity ig) {
		this.name = ig.name;
		this.description = ig.description;
		this.coordinates = ig.coordinates;
		this.ownerID = ig.ownerID;
		this.resourceManager = ig.resourceManager;
	}
    public InGameEntity() {
        this(-1, -1, null);
    }
	public InGameEntity(ResourceManager res){
		this(-1, -1, res);
	}
	public InGameEntity(int x, int y, ResourceManager res) {
		resourceManager = res;
		name = "";
		description = "";
		ownerID = "";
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
		return resourceManager.getRaceController().getRace(ownerID);
	}
	public String getOwnerId(){
		return ownerID;
	}
	protected void setOwner(String id) {
		this.ownerID = id;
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
		ownerID = null;
	}
    public void setResourceManager(ResourceManager res) {
        this.resourceManager = res;
    }
    public void read(Kryo kryo, Input input) {
        name = input.readString();
        description = input.readString();
        coordinates = kryo.readObject(input, IntPoint.class);
        ownerID = input.readString();
    }
    public void write(Kryo kryo, Output output) {
        output.writeString(name);
        output.writeString(description);
        kryo.writeObject(output, coordinates);
        output.writeString(ownerID);
    }
}
