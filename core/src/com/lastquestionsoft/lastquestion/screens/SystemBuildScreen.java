package com.lastquestionsoft.lastquestion.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.universemap.ui.LeftSideBar;

public class SystemBuildScreen extends DefaultScreen {
	private final OrthographicCamera camera;
	private final LeftSideBar sidebarLeft;
	private final InputMultiplexer inputs;
	private Texture bgTexture;

	public SystemBuildScreen(final ScreenManager screenManager) {
		super(screenManager);
		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();
		camera = new OrthographicCamera(w, h);
		camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
		camera.update();
		sidebarLeft = new LeftSideBar(screenManager, this);
		sidebarLeft.getStage().getViewport().setCamera(camera);

		bgTexture = new Texture(Gdx.files.internal("data/backgrounds/" + getResourceManager().getRaceController().getPlayerRace().getPrefix() + "buildmenu.jpg"), true);
		bgTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
		Image bg = new Image(bgTexture);
		bg.setBounds(sidebarLeft.getPosition().getWidth(), 0, Gdx.graphics.getWidth() - sidebarLeft.getPosition().getWidth(), Gdx.graphics.getHeight());

		inputs = new InputMultiplexer();
		inputs.addProcessor(sidebarLeft.getStage());
		setInputProcessor(inputs);

        sidebarLeft.getStage().addActor(bg);
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1f);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        sidebarLeft.showInfo(0);
		sidebarLeft.getStage().act(1/30.0f);
		sidebarLeft.getStage().draw();
	}

	@Override
	public void resize (int width, int height) {
		sidebarLeft.getStage().getViewport().update(width, height, true);
	}

	@Override
	public void show() {
		// TODO Auto-generated method stub
	}

	@Override
	public void hide() {
		// TODO Auto-generated method stub
	}

	@Override
	public void dispose() {
		sidebarLeft.dispose();
		bgTexture.dispose();
	}
}
