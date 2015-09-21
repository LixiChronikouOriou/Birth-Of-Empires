package com.blotunga.bote.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.blotunga.bote.ResourceManager;

public class ShapeReader {
    static public int[][] getShapeFromFile(String fileName, ResourceManager manager) {
        Pixmap galaxyShapeMap = new Pixmap(Gdx.files.internal(fileName));
        int[][] shape = new int[manager.getGridSizeX()][manager.getGridSizeY()];
        for (int j = 0; j < manager.getGridSizeY(); j++)
            for (int i = 0; i < manager.getGridSizeX(); i++) {
                int x = 0, y = 0;
                if (manager.getGridSizeX() >= 30)
                    x = (int) (i / (manager.getGridSizeX() / 30.0f));
                else
                    x = (int) (i * (30.0f / manager.getGridSizeX()));
                if (manager.getGridSizeY() >= 20)
                    y = (int) (j / (manager.getGridSizeY() / 20.0f));
                else
                    y = (int) (j * (20.0f / manager.getGridSizeY()));
                Color c = new Color(galaxyShapeMap.getPixel(x, y));
                shape[i][j] = c.a < 0.3 ? 1 : 0;
            }
        galaxyShapeMap.dispose();
        return shape;
    }
}
