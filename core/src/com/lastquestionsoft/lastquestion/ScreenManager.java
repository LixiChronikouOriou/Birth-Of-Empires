package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGeneratorLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader.FreeTypeFontLoaderParameter;
import com.badlogic.gdx.utils.ArrayMap;

public abstract class ScreenManager extends ResourceManager {
	private ArrayMap<DefaultScreen, InputProcessor> screenStorage; // some screens take a while to regenerate, so keep the around
	private BitmapFont scaledFont;
    private AssetManager manager;

	@Override
	public void create() {
		screenStorage = new ArrayMap<DefaultScreen, InputProcessor>(true, 10, DefaultScreen.class, InputProcessor.class);
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/YoungSerif-Regular.otf"));
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        param.size = (int)(16 * Gdx.graphics.getHeight()/GamePreferences.sceneHeight);
        scaledFont = generator.generateFont(param);
        generator.dispose(); // don't forget to dispose to avoid memory leaks!
        manager = null;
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
    public BitmapFont getRacialFont(String raceFontName, int size) {
    	//HACK to compensate for some sizes
    	if(raceFontName.equals("LilyUPC"))
    		size += 6;
    	if(raceFontName.equals("League Gothic"))
    		size += 2;
    	if(size < 1) size = 1;
        if(manager == null) {
            manager = new AssetManager();
            FileHandleResolver resolver = new InternalFileHandleResolver();
            manager.setLoader(FreeTypeFontGenerator.class, new FreeTypeFontGeneratorLoader(resolver));
            manager.setLoader(BitmapFont.class, ".ttf", new FreetypeFontLoader(resolver));
        }
        if(manager.update() && !manager.isLoaded("size" + size)) {
            FreeTypeFontLoaderParameter param = new FreeTypeFontLoaderParameter();
            param.fontFileName = "fonts/" + raceFontName + ".ttf";
            param.fontParameters.size = size;
            manager.load("size" + size + ".ttf", BitmapFont.class, param);
            manager.finishLoading();
        }
        BitmapFont font = manager.get("size"+size + ".ttf", BitmapFont.class);
        font.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        return font;
    }
    @Override
    public void dispose() {
    	if(manager != null)
    		manager.dispose();
    }
}
