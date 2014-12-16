package com.lastquestionsoft.lastquestion;

import java.lang.reflect.Constructor;
import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectIntMap;
import com.badlogic.gdx.utils.ObjectIntMap.Entry;

public abstract class ScreenManager extends ResourceManager {
	private ArrayMap<DefaultScreen, InputProcessor> screenStorage; // some screens take a while to regenerate, so keep the around
	private BitmapFont scaledFont;
    private ObjectIntMap<DefaultScreen> disposableScreens;

	@Override
	public void create() {
		screenStorage = new ArrayMap<DefaultScreen, InputProcessor>(true, 10, DefaultScreen.class, InputProcessor.class);
		disposableScreens = new ObjectIntMap<DefaultScreen>(10);
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/YoungSerif-Regular.otf"));
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        param.size = (int)(16 * Gdx.graphics.getHeight()/GamePreferences.sceneHeight);
        scaledFont = generator.generateFont(param);
        generator.dispose(); // don't forget to dispose to avoid memory leaks!
        loadDefaultAssets();
	}
	public DefaultScreen showScreen(Class<?> screenClass) {
		return showScreen(screenClass, false);
	}
	public DefaultScreen showScreen(Class<?> screenClass, boolean disposable) {
		DefaultScreen oldScreen = (DefaultScreen) getScreen();
		if(getScreen().getClass() != screenClass) {
    		if(isDisposableScreen(oldScreen)) {
    			removeScreen(oldScreen);
    			oldScreen.dispose();
    		}

			DefaultScreen screen = getScreenType(screenClass);
			if(screen == null) {
				try {
					Constructor<?> ctor = screenClass.getConstructor(ScreenManager.class);
					screen = (DefaultScreen)ctor.newInstance(new Object[] {this});
					addScreen(screen, disposable);
					saveInputProcessor(screen, screen.getInputProcessor());
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			setScreen(screen);
			screen.setInputProcessor(getInputProcessorForScreen(screen));
			return screen;
		} else
			return oldScreen;
	}
	private boolean isDisposableScreen(DefaultScreen screen) {
		return disposableScreens.get(screen, 0) != 0;
	}
	private void addScreen(DefaultScreen screen, boolean disposable) {
		disposableScreens.put(screen, disposable ? 1 : 0);
		screenStorage.put(screen, null);
	}
	private void removeScreen(DefaultScreen screen) {
		screenStorage.removeKey(screen);
		disposableScreens.remove(screen, 0);
	}
	private void saveInputProcessor(DefaultScreen screen, InputProcessor inputProcessor) {
		screenStorage.setValue(screenStorage.indexOfKey(screen), inputProcessor);
	}
	private InputProcessor getInputProcessorForScreen(DefaultScreen screen) {
		return screenStorage.get(screen);
	}
	private DefaultScreen getScreenType(Class<?> screentype) {
		for(DefaultScreen sc : screenStorage.keys)
			if(sc != null && ((Object)sc).getClass() == screentype)
				return sc;
		return null;
	}
	public BitmapFont getScaledFont() {
		return scaledFont;
	}
	private void loadDefaultAssets() {
		getAssetManager().load("data/uiskin.json", Skin.class);
		getAssetManager().load("data/symbols/symbols.pack", TextureAtlas.class);
		getAssetManager().load("data/races/majors.pack", TextureAtlas.class);
		TextureParameter param = new TextureParameter();
		param.genMipMaps = true;
		param.minFilter = TextureFilter.MipMapLinearLinear;
		param.magFilter = TextureFilter.Linear;
		getAssetManager().load("data/mainmenu.jpg", Texture.class, param);
		getAssetManager().finishLoading();
	}
    @Override
	public void dispose() {
    	super.dispose();
    	for(Iterator<Entry<DefaultScreen>> iter = disposableScreens.entries().iterator(); iter.hasNext();) {
    		Entry<DefaultScreen> screen = iter.next();
    		screen.key.dispose();
    	}
    }
}
