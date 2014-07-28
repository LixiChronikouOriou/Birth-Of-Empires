package com.lastquestionsoft.lastquestion.galaxy;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.constants.StarType;
import com.lastquestionsoft.lastquestion.races.RaceController;
import com.lastquestionsoft.lastquestion.utils.ShapeReader;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public class UniverseMap {
	private final Array<StarSystem> starSystems;
	private final StarNameGenerator starNameGenerator;
	private final UniverseRenderer renderer;
	private final RaceController raceController;

	public UniverseMap(UniverseRenderer renderer) {
		this.renderer = renderer;
		starSystems = new Array<StarSystem>();
		starNameGenerator = new StarNameGenerator();
		raceController = new RaceController();

		generateSectors();

	}
	public StarSystem getStarSystemAt(int x, int y) {
		return starSystems.get(y + x*GamePreferences.gridSize);
	}
	private void generateSectors() {
		int[][] shape = ShapeReader.getShapeFromFile("data/galaxy/shapes/spiral.png");
		// first generate sectors with stars in them
		for(int i = 0; i < GamePreferences.gridSize; i++)
			for(int j = 0; j < GamePreferences.gridSize; j++) {
				StarSystem st = new StarSystem("Sector at " + i + "," + j, new Vector2(i,j));
				int weight = (int) (Math.random()*100) + 1; // number between 1 and 100
				if( (shape[i][j] == 1) && (GamePreferences.starDensity / weight >= 1) ) {
					st.createStar(StarType.getNewStarOnChance(), starNameGenerator);
				}
				//System.out.println(i*GamePreferences.gridSize + j);
				starSystems.add(st);
			}
	}
	public void processTurn() {
		renderer.updateScreen();
	}
	private boolean isInGrid(int x, int y) {
		return x >= 0 && x < GamePreferences.gridSize && y >=0 && y < GamePreferences.gridSize;
	}
}
