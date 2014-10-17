package com.lastquestionsoft.lastquestion.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.ui.LeftSideBar;
import com.lastquestionsoft.lastquestion.ui.systemview.SystemBuildList;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class SystemBuildScreen extends DefaultScreen {
	private final OrthographicCamera camera;
	private final LeftSideBar sidebarLeft;
	private final InputMultiplexer inputs;
	private Texture bgTexture;
	private SystemBuildList buildList;
	private int selectedProduction;
	private TextButton[] buttons;
	//buttons: Build List, Production, Energy, Structures, Trade

	public SystemBuildScreen(final ScreenManager screenManager) {
		super(screenManager);
		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();
		camera = new OrthographicCamera(w, h);
		camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
		camera.update();
		sidebarLeft = new LeftSideBar(screenManager, this);
		sidebarLeft.getStage().getViewport().setCamera(camera);

		bgTexture = screenManager.getAssetManager().get("data/backgrounds/" + getResourceManager().getRaceController().getPlayerRace().getPrefix() + "buildmenu.jpg");
		Image bg = new Image(bgTexture);
		bg.setBounds(sidebarLeft.getPosition().getWidth(), 0, Gdx.graphics.getWidth() - sidebarLeft.getPosition().getWidth(), Gdx.graphics.getHeight());
		bg.addListener(new InputListener() {
			@Override
			public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
				System.out.println("x = " + x + " y = " + y);
				return false;
			}
		});

		inputs = new InputMultiplexer();
		inputs.addProcessor(sidebarLeft.getStage());
		setInputProcessor(inputs);

        sidebarLeft.getStage().addActor(bg);
		buildList = new SystemBuildList(screenManager, sidebarLeft.getStage(), sidebarLeft.getSkin(), sidebarLeft.getPosition(), selectedProduction);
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
		ScreenManager screenManager = (ScreenManager)game;
		IntPoint coord = screenManager.getUniverseMap().getSelectedCoordValue();
		if(!coord.equals(new IntPoint())) {
			sidebarLeft.setStarSystemInfo(screenManager.getUniverseMap().getStarSystemAt(coord));
			buildList.setStarSystem(screenManager.getUniverseMap().getStarSystemAt(coord));
			buildList.show();
		}
		System.out.println(sidebarLeft.getStarSystemCoord());
	}

	@Override
	public void hide() {
		buildList.hide();
	}

	@Override
	public void dispose() {
		sidebarLeft.dispose();
	}
}
