package com.lastquestionsoft.lastquestion.ai;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.ObjectFloatMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResearchType;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Research;
import com.lastquestionsoft.lastquestion.races.ResearchInfo;

public class ResearchAI {
	public static void calc(ResourceManager manager) {
		ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
		ObjectFloatMap<Major> techlevelsMap = new ObjectFloatMap<Major>();
		FloatArray techlevelsList = new FloatArray();
		for(int i = 0; i < majors.size; i++) {
			Major major = majors.getValueAt(i);
			//for humans do nothing
			if(major == null || major.aHumanPlays())
				continue;
			Research research = major.getEmpire().getResearch();
			double techLevel = 0;
			for(int j = ResearchType.BIO.getType(); j < ResearchType.UNIQUE.getType(); j++) {
				ResearchType rt = ResearchType.fromInt(j);
				techLevel += research.getResearchLevel(rt);
			}
			techLevel /= 6.0f;
			techlevelsList.add((float)techLevel);

			if(!research.isUniqueReady())
				if(!research.getResearchInfo().getChoiceTaken())
					techlevelsMap.put(major, (float)techLevel);
		}
		techlevelsList.sort();
		techlevelsList.reverse();
		int cnt = Math.min(techlevelsList.size, 2);
		//only the first two majors with the best or second best techlevel will try to research a special field
		for(int i = 0; i < cnt; i++) {
			for(ObjectFloatMap.Entries<Major> iter = techlevelsMap.entries().iterator(); iter.hasNext(); ) {
				ObjectFloatMap.Entry<Major> e = iter.next();
				if(GameConstants.Equals(techlevelsList.get(i), e.value)) {
					Major major = e.key;
					Research research = major.getEmpire().getResearch();
					ResearchInfo ri = research.getResearchInfo();
					if(ri.getChoiceTaken())
						break;

					int uniqueTech = research.getUniqueTech() + 1;
					if(uniqueTech < research.getBioTech() && uniqueTech < research.getEnergyTech() && uniqueTech < research.getComputerTech()
							&& uniqueTech < research.getConstructionTech() && uniqueTech < research.getPropulsionTech() && uniqueTech < research.getWeaponTech()) {
						int complex = (int)(Math.random() * 3 + 1);
						ri.setUniqueResearchChoosePossibility(complex);
						research.setPercentage(ResearchType.UNIQUE, 100);
						String name = ri.getCurrentResearchComplex().getComplexName();
						Gdx.app.debug("ResearchAI", String.format("calc(): %s choose in unique complex '%s' field %d and set level to 100%%", major.getRaceId(), name, complex));
					}
				}
			}
		}
	}
}
