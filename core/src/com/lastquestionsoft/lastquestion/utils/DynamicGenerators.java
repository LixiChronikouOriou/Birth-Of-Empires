package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer.Cell;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.lastquestionsoft.lastquestion.GamePreferences;

public class DynamicGenerators {
	static public TiledMapTileLayer generateGridLayer() {
		TiledMapTileLayer gridlayer = new TiledMapTileLayer(GamePreferences.gridSizeX,
															GamePreferences.gridSizeY,
															GamePreferences.spriteSize,
															GamePreferences.spriteSize);
		Pixmap gridpixmap = new Pixmap( GamePreferences.spriteSize, GamePreferences.spriteSize, Format.RGBA8888 );
		gridpixmap.setColor(Color.BLACK);
		for(int i = 0; i < 2; i++)
			gridpixmap.drawRectangle(i, i, GamePreferences.spriteSize - i*2, GamePreferences.spriteSize - i*2);
		Texture tex = new Texture(gridpixmap, true);
		tex.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.MipMapLinearLinear);
		TextureRegion tr = new TextureRegion(tex);
		DynamicTextureManager.register(tr, gridpixmap);

		for(int j = 0; j < GamePreferences.gridSizeY; j++)
			for(int i = 0; i < GamePreferences.gridSizeX; i++) {
				Cell cell = new Cell();
				cell.setTile(new StaticTiledMapTile(tr));
				gridlayer.setCell(i, j, cell);

			}
		return gridlayer;
	}
}
