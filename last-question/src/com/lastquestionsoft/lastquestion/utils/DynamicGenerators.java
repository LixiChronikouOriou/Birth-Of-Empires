package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer.Cell;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.lastquestionsoft.lastquestion.GamePreferences;

public class DynamicGenerators {
	static public TiledMapTileLayer generateGridLayer() {
		TiledMapTileLayer gridlayer = new TiledMapTileLayer(GamePreferences.gridSize*GamePreferences.gridSize,
															GamePreferences.gridSize*GamePreferences.gridSize,
															GamePreferences.spriteSize,
															GamePreferences.spriteSize);
		Pixmap gridpixmap = new Pixmap( GamePreferences.spriteSize, GamePreferences.spriteSize, Format.RGBA8888 );
		gridpixmap.setColor(Color.GREEN);
		for(int i = 0; i < 4; i++)
			gridpixmap.drawRectangle(i, i, GamePreferences.spriteSize - i*2, GamePreferences.spriteSize - i*2);	
		TextureRegion tex = new TextureRegion(new Texture(gridpixmap));
		DynamicTextureManager.register(tex, gridpixmap);

		for(int i = 0; i < GamePreferences.gridSize; i++)
			for(int j = 0; j < GamePreferences.gridSize; j++) {
				Cell cell = new Cell();
				cell.setTile(new StaticTiledMapTile(tex));				
				gridlayer.setCell(i, j, cell);
				
			}
		return gridlayer;
	}

}
