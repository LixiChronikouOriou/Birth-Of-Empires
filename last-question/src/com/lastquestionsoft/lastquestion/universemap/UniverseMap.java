package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.utils.ShapeReader;

public class UniverseMap {
	Array<StarSystem> starSystems;
	
	public UniverseMap() {
		starSystems = new Array<StarSystem>();
		int[][] shape = ShapeReader.getShapeFromFile("data/galaxy/shapes/spiral.png");
		// first generate sectors with stars in them
		for(int i = 0; i < GamePreferences.gridSize; i++)
			for(int j = 0; j < GamePreferences.gridSize; j++) {
				StarSystem st = new StarSystem("Sector at " + i + "," + j, new Vector2(i,j));
				int weight = (int) (Math.random()*100) + 1; // number between 1 and 100
				if( (shape[i][j] == 1) && (GamePreferences.starDensity / weight >= 1) ) {
					st.createStar(StarType.getNewStarOnChance());
				}
				starSystems.add(st);
			}
		//TODO: add anomalies
	}
	public StarSystem getStarSystemAt(int x, int y) {
		return starSystems.get(x + y*GamePreferences.gridSize);
	}

}
