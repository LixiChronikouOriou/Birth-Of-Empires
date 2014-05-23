package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.ArrayMap;

public abstract class ScreenManager extends Game {
	private ArrayMap<DefaultScreen, InputProcessor> screenStorage; // some screens take a while to regenerate, so keep the around
	private BitmapFont scaledFont;

	@Override
	public void create() {
		screenStorage = new ArrayMap<DefaultScreen, InputProcessor>(DefaultScreen.class, InputProcessor.class);
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/YoungSerif-Regular.otf"));
        FreeTypeFontParameter param = new FreeTypeFontParameter();
        param.size = (int)(16 * Gdx.graphics.getHeight()/GamePreferences.sceneHeight);
        scaledFont = generator.generateFont(param);
        generator.dispose(); // don't forget to dispose to avoid memory leaks!
	}
	public boolean isDisposableScreen(DefaultScreen screen) {
		if(screenStorage.containsKey(screen))
			return false;
		return true;
	}
	public void addScreen(DefaultScreen screen) {
		screenStorage.put(screen, null);
	}
	public void saveInputProcessor(DefaultScreen screen, InputProcessor inputProcessor) {
		screenStorage.setValue(screenStorage.indexOfKey(screen), inputProcessor);
	}
	public InputProcessor getInputProcessorForScreen(DefaultScreen screen) {
		return screenStorage.get(screen);
	}
	public DefaultScreen getScreenType(Class<?> screentype) {
		for(DefaultScreen sc : screenStorage.keys)
			if(sc != null && sc.getClass() == screentype)
				return sc;
		return null;
	}
	public BitmapFont getScaledFont() {
		return scaledFont;
	}
}
