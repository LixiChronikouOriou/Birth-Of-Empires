package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.lastquestionsoft.lastquestion.ResourceManager;

public class ShapeReader {
	static public int[][] getShapeFromFile(String fileName, ResourceManager manager) {
		Pixmap galaxyShapeMap = new Pixmap(Gdx.files.internal(fileName));
		int[][] shape = new int[manager.getGridSizeX()][manager.getGridSizeY()];
		for(int j = 0; j < manager.getGridSizeY(); j++)
			for(int i = 0; i < manager.getGridSizeX(); i++) {
				if(manager.getGridSizeX() >= 32)
					shape[i][j] = Math.abs(galaxyShapeMap.getPixel((int)(i / (manager.getGridSizeX()/32.0f)),
																   (int)(j / (manager.getGridSizeY()/32.0f)))) > 50 ? 1 : 0;
		        else
					shape[i][j] = Math.abs(galaxyShapeMap.getPixel((int)(i * (32.0f/manager.getGridSizeX())),
							   									   (int)(j * (32.0f/ manager.getGridSizeY())))) > 50 ? 1 : 0;
			}
		galaxyShapeMap.dispose();
		return shape;
	}
}
