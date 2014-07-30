package com.lastquestionsoft.lastquestion.galaxy;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.constants.StarType;
import com.lastquestionsoft.lastquestion.utils.ShapeReader;

public class UniverseMap {
	private final Array<StarSystem> starSystems;
	private final UniverseRenderer renderer; ///< this extends the resourceManager so it's safe to use

	public UniverseMap(UniverseRenderer renderer) {
		this.renderer = renderer;
		starSystems = new Array<StarSystem>();

		generateSectors();

	}
	public StarSystem getStarSystemAt(int x, int y) {
		return starSystems.get(y + x*GamePreferences.gridSizeY);
	}
	private void generateSectors() {
		int[][] shape = ShapeReader.getShapeFromFile("data/galaxy/shapes/spiral.png");
		// first generate sectors with stars in them
		for(int i = 0; i < GamePreferences.gridSizeX; i++)
			for(int j = 0; j < GamePreferences.gridSizeY; j++) {
				StarSystem st = new StarSystem("Sector at " + i + "," + j, new Vector2(i,j), renderer.getResourceManager());
				int weight = (int) (Math.random()*100) + 1; // number between 1 and 100
				if( (shape[i][j] == 1) && (GamePreferences.starDensity / weight >= 1) ) {
					st.createStar(StarType.getNewStarOnChance(), renderer.getResourceManager().getStarNameGenerator());
				}
				//System.out.println(i*GamePreferences.gridSize + j);
				starSystems.add(st);
			}
	}
	public void processTurn() {
		renderer.updateScreen();
	}
	private boolean isInGrid(int x, int y) {
		return x >= 0 && x < GamePreferences.gridSizeX && y >=0 && y < GamePreferences.gridSizeY;
	}
}
