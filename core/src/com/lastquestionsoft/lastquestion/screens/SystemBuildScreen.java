package com.lastquestionsoft.lastquestion.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.universemap.ui.LeftSideBar;
import com.lastquestionsoft.lastquestion.universemap.ui.SystemBuildList;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class SystemBuildScreen extends DefaultScreen {
	private final OrthographicCamera camera;
	private final LeftSideBar sidebarLeft;
	private final InputMultiplexer inputs;
	private Texture bgTexture;
	private SystemBuildList buildList;
	private int selectedProduction;

	public SystemBuildScreen(final ScreenManager screenManager) {
		super(screenManager);
		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();
		camera = new OrthographicCamera(w, h);
		camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
		camera.update();
		sidebarLeft = new LeftSideBar(screenManager, this);
		sidebarLeft.getStage().getViewport().setCamera(camera);
		selectedProduction = 0;

		bgTexture = screenManager.getAssetManager().get("data/backgrounds/" + getResourceManager().getRaceController().getPlayerRace().getPrefix() + "buildmenu.jpg");
		Image bg = new Image(bgTexture);
		bg.setBounds(sidebarLeft.getPosition().getWidth(), 0, Gdx.graphics.getWidth() - sidebarLeft.getPosition().getWidth(), Gdx.graphics.getHeight());
		bg.addListener(new InputListener() {
			@Override
			public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
				//TODO: temporary stuff, move to soeme buttons
				if(selectedProduction == 0)
					selectedProduction++;
				else
					selectedProduction--;
				System.out.println("x = " + x + " y = " + y + " selprod = " + selectedProduction);
				ScreenManager screenManager = (ScreenManager)game;
				IntPoint coord = screenManager.getUniverseMap().getSelectedCoordValue();
				if(!coord.equals(new IntPoint())) {
					buildList.clear();
					buildList = new SystemBuildList(screenManager, screenManager.getUniverseMap().getStarSystemAt(coord), sidebarLeft.getStage(), sidebarLeft.getSkin(), sidebarLeft.getPosition(), selectedProduction);
				}
				return false;
			}
		});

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
		ScreenManager screenManager = (ScreenManager)game;
		IntPoint coord = screenManager.getUniverseMap().getSelectedCoordValue();
		if(!coord.equals(new IntPoint())) {
			sidebarLeft.setStarSystemInfo(screenManager.getUniverseMap().getStarSystemAt(coord));
			buildList = new SystemBuildList(screenManager, screenManager.getUniverseMap().getStarSystemAt(coord), sidebarLeft.getStage(), sidebarLeft.getSkin(), sidebarLeft.getPosition(), selectedProduction);
		}
		System.out.println(sidebarLeft.getStarSystemCoord());
	}

	@Override
	public void hide() {
		// TODO Auto-generated method stub
	}

	@Override
	public void dispose() {
		sidebarLeft.dispose();
	}
}
