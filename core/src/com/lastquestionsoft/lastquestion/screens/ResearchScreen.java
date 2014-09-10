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

public class ResearchScreen extends DefaultScreen {
	private final OrthographicCamera camera;
	private final LeftSideBar sidebarLeft;
	private final InputMultiplexer inputs;
	private Texture bgTexture;
	private Texture bgTexture2;

	public ResearchScreen(final ScreenManager screenManager) {
		super(screenManager);
		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();
		camera = new OrthographicCamera(w, h);
		camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
		camera.update();
		sidebarLeft = new LeftSideBar(screenManager, this);
		sidebarLeft.getStage().getViewport().setCamera(camera);

		bgTexture = new Texture(Gdx.files.internal("data/backgrounds/" + getResourceManager().getRaceController().getPlayerRace().getPrefix() + "researchmenu.jpg"), true);
		bgTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
		Image bg = new Image(bgTexture);
		bg.setBounds(sidebarLeft.getPosition().getWidth(), sidebarLeft.getPosition().getWidth(), Gdx.graphics.getWidth() - sidebarLeft.getPosition().getWidth(), Gdx.graphics.getHeight() - sidebarLeft.getPosition().getWidth());
		bgTexture2 = new Texture(Gdx.files.internal("data/backgrounds/" + getResourceManager().getRaceController().getPlayerRace().getPrefix() + "researchV3.jpg"), true);
		bgTexture2.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
		Image bg2 = new Image(bgTexture2);
		bg2.setBounds(sidebarLeft.getPosition().getWidth(), 0, bg.getWidth(), sidebarLeft.getPosition().getWidth());

		inputs = new InputMultiplexer();
		inputs.addProcessor(sidebarLeft.getStage());
		setInputProcessor(inputs);

        sidebarLeft.getStage().addActor(bg);
        sidebarLeft.getStage().addActor(bg2);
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
		System.out.println("Disposing starsystem screen");
		sidebarLeft.dispose();
		bgTexture.dispose();
		bgTexture2.dispose();
	}
}

