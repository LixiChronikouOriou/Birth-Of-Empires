package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public abstract class DefaultScreen implements Screen {
	protected ResourceManager game;

	public DefaultScreen(ResourceManager game) {
		this.game = game;
	}
	public void setInputProcessor(InputProcessor inputProcessor) {
		Gdx.input.setInputProcessor(inputProcessor);
	}
	public ResourceManager getResourceManager() {
		return game;
	}
	@Override
	public void resize(int width, int height) {
	}
	@Override
	public void pause() {
	}
	@Override
	public void resume() {
	}
	@Override
	public void dispose() {
	}
	public Image drawLine(float x1, float x2, float y1, float y2, float lineWidth, Color color) {
		Texture lineTexture = game.getAssetManager().get("graphics/ui/line.png", Texture.class);
		lineTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
		Image rangeImage = new Image();
		rangeImage.setTouchable(Touchable.disabled);
		Sprite sp = new Sprite(lineTexture);
		sp.setColor(color);
		rangeImage.setOrigin(rangeImage.getImageWidth()/2, rangeImage.getImageHeight());
		rangeImage.setDrawable(new SpriteDrawable(sp));

		float dist = GameConstants.distBetween(x1, x2, y1, y2);
		rangeImage.setBounds(x1, y1 - lineWidth/2, lineWidth, dist);
		float angle = GameConstants.angleBetween(x1, x2, y1, y2);
		rangeImage.rotateBy((-1)*angle);
		return rangeImage;
	}
	public Image drawLine(IntPoint begin, IntPoint end, float lineWidth, Color color) {
		float x1 = begin.x*GamePreferences.spriteSize;
		float x2 = end.x*GamePreferences.spriteSize;
		float y1 = begin.y*GamePreferences.spriteSize;
		float y2 = end.y*GamePreferences.spriteSize;

		x1 += GamePreferences.spriteSize/2;
		x2 += GamePreferences.spriteSize/2;
		y1 += GamePreferences.spriteSize/2;
		y2 += GamePreferences.spriteSize/2;

		return drawLine(x1, x2, y1, y2, lineWidth, color);
	}
}
