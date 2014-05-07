package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.lastquestionsoft.lastquestion.GamePreferences;

public class ShapeReader {	
	static public int[][] getShapeFromFile(String fileName) {
		Pixmap galaxyShapeMap = new Pixmap(Gdx.files.internal(fileName));
		int[][] shape = new int[GamePreferences.gridSize][GamePreferences.gridSize];
		for(int i = 0; i < GamePreferences.gridSize; i++)
			for(int j = 0; j < GamePreferences.gridSize; j++) {
				if(GamePreferences.gridSize >= 32)
					shape[i][j] = Math.abs(galaxyShapeMap.getPixel((int)((float)i / ((float)GamePreferences.gridSize/32.0f)),
																   (int)((float)j / ((float)GamePreferences.gridSize/32.0f)))) > 100 ? 1 : 0;
		        else
					shape[i][j] = Math.abs(galaxyShapeMap.getPixel((int)(i * (32.0f/GamePreferences.gridSize)),
							   									   (int)(j * (32.0f/GamePreferences.gridSize)))) > 100 ? 1 : 0;		        	
			}
		galaxyShapeMap.dispose();
		return shape;
	}
}
