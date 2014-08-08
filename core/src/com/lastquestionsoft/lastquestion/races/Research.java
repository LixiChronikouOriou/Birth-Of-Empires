package com.lastquestionsoft.lastquestion.races;

public class Research {
	// current research levels:
	private int bioTech;			// current biotech level of the empire
	private int energyTech;			// current energy technology level of the empire
	private int computerTech;		// current computer technology level of the empire
	private int propulsionTech;		// current propulsion technology level of the empire
	private int constructionTech;	// current construction technology level of the empire
	private int weaponTech;			// current weapon technology level of the empire
	private int uniqueTech;			// current unique technology level of the empire
	//percentile balances of each of the research areas
	private int bioPercentage;
	private int energyPercentage;
	private int computerPercentage;
	private int propulsionPercentage;
	private int constructionPercentage;
	private int weaponPercentage;
	private int uniquePercentage;
	//current research points for the different areas
	private float bioRP;
	private float energyRP;
	private float computerRP;
	private float propulsionRP;
	private float constructionRP;
	private float weaponRP;
	private float uniqueRP;
	//if the research is locked, we can't modify the percentile value
	private boolean bioLocked;
	private boolean energyLocked;
	private boolean computerLocked;
	private boolean propulsionLocked;
	private boolean constructionLocked;
	private boolean weaponLocked;
	private boolean uniqueLocked;
	//bonus for the research areas
	private int bioTechBoni;
	private int energyTechBoni;
	private int computerTechBoni;
	private int propulsionTechBoni;
	private int constructionTechBoni;
	private int weaponTechBoni;
	//TODO: private ResearchInfo researchInfo;
	private boolean uniqueReady;	// is a unique research ready, we can start the next one
	private int numberOfUnique;		// counter of the unique research
	String[] strMessage; // shows what was researched -- // TODO check if needed
}
