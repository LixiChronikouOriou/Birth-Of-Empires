package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.lastquestionsoft.lastquestion.GamePreferences;

public class ShapeReader {
	static public int[][] getShapeFromFile(String fileName) {
		Pixmap galaxyShapeMap = new Pixmap(Gdx.files.internal(fileName));
		int[][] shape = new int[GamePreferences.gridSizeX][GamePreferences.gridSizeY];
		for(int i = 0; i < GamePreferences.gridSizeX; i++)
			for(int j = 0; j < GamePreferences.gridSizeY; j++) {
				if(GamePreferences.gridSizeX >= 32)
					shape[i][j] = Math.abs(galaxyShapeMap.getPixel((int)(i / (GamePreferences.gridSizeX/32.0f)),
																   (int)(j / (GamePreferences.gridSizeX/32.0f)))) > 100 ? 1 : 0;
		        else
					shape[i][j] = Math.abs(galaxyShapeMap.getPixel((int)(i * (32.0f/GamePreferences.gridSizeX)),
							   									   (int)(j * (32.0f/GamePreferences.gridSizeX)))) > 100 ? 1 : 0;
			}
		galaxyShapeMap.dispose();
		return shape;
	}
}
