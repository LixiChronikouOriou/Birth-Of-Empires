package com.lastquestionsoft.lastquestion.starsystem;

import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.SystemOwningStatus;
import com.lastquestionsoft.lastquestion.galaxy.Sector;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class StarSystem extends Sector {
	private SystemOwningStatus owningStatus;
	private double inhabitants;
	//TODO: private AssemblyList assemblyList;
	public StarSystem(String name, IntPoint position, ResourceManager res) {
		super(res);
		this.name = name;
		this.coordinates = position;
	}
}