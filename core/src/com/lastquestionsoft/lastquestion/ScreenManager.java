package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;

public abstract class ScreenManager extends Game {
	private ArrayMap<Screen, InputProcessor> screenStorage; // some screens take a while to regenerate, so keep the around
	@Override
	public void create() {
		screenStorage = new ArrayMap<Screen, InputProcessor>(Screen.class, InputProcessor.class);
	}
	public Array<Screen> getNonDisposableScreens() {
		return new Array<Screen>(screenStorage.keys);
	}
	public boolean isDisposableScreen(Screen screen) {
		if(screenStorage.containsKey(screen))
			return false;
		return true;
	}
	public void addScreen(Screen screen) {
		screenStorage.put(screen, null);
	}
	public void saveInputProcessor(Screen screen, InputProcessor inputProcessor) {
		screenStorage.setValue(screenStorage.indexOfKey(screen), inputProcessor);
	}
	public InputProcessor getInputProcessorForScreen(Screen screen) {
		return screenStorage.get(screen);
	}
}
