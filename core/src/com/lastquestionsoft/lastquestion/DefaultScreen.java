package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;

public abstract class DefaultScreen implements Screen {
	protected ResourceManager game;
	protected InputProcessor inputProcessor;

	public DefaultScreen(ResourceManager game) {
		this.game = game;
	}

	public void setInputProcessor(InputProcessor inputProcessor) {
		this.inputProcessor = inputProcessor;
		Gdx.input.setInputProcessor(inputProcessor);
	}

	public InputProcessor getInputProcessor() {
		return inputProcessor;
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
}
