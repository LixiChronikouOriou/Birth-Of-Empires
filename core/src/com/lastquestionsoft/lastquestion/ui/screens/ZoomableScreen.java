package com.lastquestionsoft.lastquestion.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.tests.utils.OrthoCamController;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ui.LeftSideBar;
import com.lastquestionsoft.lastquestion.utils.GestureCameraController;
import com.lastquestionsoft.lastquestion.utils.IntPoint;
import com.lastquestionsoft.lastquestion.utils.SimpleDirectionGestureDetector;

public abstract class ZoomableScreen extends DefaultScreen {
	private final OrthographicCamera camera;
	private GestureCameraController cameraControllerGesture;
	private OrthoCamController cameraControllerOrtho;
	private final OrthographicCamera menuCamera;
	private Image background;
	protected Image backgroundBottom;
	private String menuPath;
	protected Skin skin;
	protected final InputMultiplexer inputs;
	protected Stage mainStage;
	protected final LeftSideBar sidebarLeft;

	public ZoomableScreen(final ScreenManager screenManager, String backgroundFile, String backgroundBottomFile) {
		this(screenManager, backgroundFile, backgroundBottomFile, false);
	}
	public ZoomableScreen(final ScreenManager screenManager, String backgroundFile, String backgroundBottomFile, boolean zoomable) {
		super(screenManager);
		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();

		menuCamera = new OrthographicCamera(w, h);
		menuCamera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
		menuCamera.update();

		sidebarLeft = new LeftSideBar(screenManager, this);
		sidebarLeft.getStage().getViewport().setCamera(menuCamera);

		camera = new OrthographicCamera(w, h);
		camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
		camera.update();

		cameraControllerGesture = new GestureCameraController(camera, 0.4f, 1.0f);
		cameraControllerOrtho = new OrthoCamController(camera, 0.4f, 0.8f);

		mainStage = new Stage();
		mainStage.getViewport().setCamera(camera);

		inputs = new InputMultiplexer();
		if(zoomable) {
			inputs.addProcessor(new GestureDetector(cameraControllerGesture));
			inputs.addProcessor(cameraControllerOrtho);
		}
		inputs.addProcessor(mainStage);
		inputs.addProcessor(sidebarLeft.getStage());
		final Major playerRace = screenManager.getRaceController().getPlayerRace();
		inputs.addProcessor(new SimpleDirectionGestureDetector(new SimpleDirectionGestureDetector.DirectionListener() {
			Array<IntPoint> systemList = playerRace.getEmpire().getSystemList();
			int currentIndex = systemList.indexOf(sidebarLeft.getStarSystemCoord(), false);
			public void applyNewIndex() {
				screenManager.getUniverseMap().setSelectedCoordValue(systemList.get(currentIndex));
				show();
			}
			@Override
			public void onUp() {
				onLeft();
			}
			@Override
			public void onRight() {
				if(currentIndex < systemList.size-1)
					currentIndex++;
				else currentIndex = 0;
					applyNewIndex();
			}
			@Override
			public void onLeft() {
				if(currentIndex > 0)
					currentIndex--;
				else currentIndex = systemList.size - 1;
				applyNewIndex();
			}
			@Override
			public void onDown() {
				onRight();
			}
		}));
		setInputProcessor(inputs);

		menuPath = getResourceManager().getRaceController().getPlayerRace().getPrefix();
		int offset = 0;
		if(!backgroundBottomFile.equals("")) {
			float bottomWidth = GameConstants.hToRelative(190);
			offset = (int)bottomWidth;
			TextureRegion bgTexture = sidebarLeft.getBackgroundAtlas().findRegion(menuPath + backgroundBottomFile);
			backgroundBottom = new Image(bgTexture);
			backgroundBottom.setBounds(sidebarLeft.getPosition().getWidth(), 0, Gdx.graphics.getWidth() - sidebarLeft.getPosition().getWidth(), bottomWidth);
			backgroundBottom.addListener(new InputListener() {
				@Override
				public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
					System.out.println("x = " + x + " y = " + y);
					return false;
				}
			});

			mainStage.addActor(backgroundBottom);
		}
		if(!backgroundFile.equals("")) {
			TextureRegion bgTexture = sidebarLeft.getBackgroundAtlas().findRegion(menuPath + backgroundFile);
			background = new Image(bgTexture);
			background.setBounds(sidebarLeft.getPosition().getWidth(), offset, Gdx.graphics.getWidth() - sidebarLeft.getPosition().getWidth(), Gdx.graphics.getHeight() - offset);
			background.addListener(new InputListener() {
				@Override
				public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
					System.out.println("x = " + x + " y = " + y);
					return false;
				}
				@Override
				public boolean keyDown (InputEvent event, int keycode) {
					Array<IntPoint> systemList = playerRace.getEmpire().getSystemList();
					int currentIndex = systemList.indexOf(sidebarLeft.getStarSystemCoord(), false);
					if(keycode == Keys.LEFT) {
						if(currentIndex > 0)
							currentIndex--;
						else currentIndex = systemList.size - 1;
						screenManager.getUniverseMap().setSelectedCoordValue(systemList.get(currentIndex));
						show();
					} else if(keycode == Keys.RIGHT) {
						if(currentIndex < systemList.size-1)
							currentIndex++;
						else currentIndex = 0;
						screenManager.getUniverseMap().setSelectedCoordValue(systemList.get(currentIndex));
						show();
					}
					return false;
				}
			});
			mainStage.addActor(background);
		}
		mainStage.setKeyboardFocus(background);

		skin = sidebarLeft.getSkin();
	}
	public void setBackground(String backgroundFile) {
		background.setDrawable(new TextureRegionDrawable(sidebarLeft.getBackgroundAtlas().findRegion(menuPath + backgroundFile)));
	}
	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1f);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
		sidebarLeft.getStage().act(1/30.0f);
		sidebarLeft.getStage().draw();

		mainStage.act(1/30.0f);
		mainStage.draw();
	}
	@Override
	public void resize (int width, int height) {
		sidebarLeft.getStage().getViewport().update(width, height, true);
		mainStage.getViewport().update(width, height, true);
	}
	@Override
	public void dispose() {
		sidebarLeft.dispose();
	}
	@Override
	public void show() {
		setInputProcessor(inputs);
		sidebarLeft.showInfo(0);
	}
	public LeftSideBar getLeftSideBar() {
		return sidebarLeft;
	}
	public void setBackgroundSize(int width, int height) {
		background.setSize(width, height);
	}
}
