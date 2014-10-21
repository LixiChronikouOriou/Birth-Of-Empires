package com.lastquestionsoft.lastquestion.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.ui.LeftSideBar;
import com.lastquestionsoft.lastquestion.ui.systemview.SystemBuildList;
import com.lastquestionsoft.lastquestion.ui.systemview.SystemProduction;
import com.lastquestionsoft.lastquestion.ui.systemview.SystemViewButtonType;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class SystemBuildScreen extends DefaultScreen {
	private final OrthographicCamera camera;
	private final LeftSideBar sidebarLeft;
	private final InputMultiplexer inputs;
	private SystemViewButtonType selectedButton;
	private SystemBuildList buildList;
	private SystemProduction productionView;
	private TextButton[] buttons;
	private int numButtons = SystemViewButtonType.values().length;
	private Skin skin;
	private Image background;
	private String menuPath;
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
		skin = sidebarLeft.getSkin();
		menuPath = "data/backgrounds/" + getResourceManager().getRaceController().getPlayerRace().getPrefix();

		Texture bgTexture = screenManager.getAssetManager().get(menuPath + "buildmenu.jpg");
		background = new Image(bgTexture);
		background.setBounds(sidebarLeft.getPosition().getWidth(), 0, Gdx.graphics.getWidth() - sidebarLeft.getPosition().getWidth(), Gdx.graphics.getHeight());
		background.addListener(new InputListener() {
			@Override
			public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
				System.out.println("x = " + x + " y = " + y);
				return false;
			}
		});

		inputs = new InputMultiplexer();
		inputs.addProcessor(sidebarLeft.getStage());
		setInputProcessor(inputs);

        sidebarLeft.getStage().addActor(background);
		buildList = new SystemBuildList(screenManager, sidebarLeft.getStage(), sidebarLeft.getSkin(), sidebarLeft.getPosition());
		productionView = new SystemProduction(screenManager, sidebarLeft.getStage(), sidebarLeft.getSkin(), sidebarLeft.getPosition(), buildList);

		buttons = new TextButton[numButtons];
		TextButtonStyle style = skin.get("default", TextButtonStyle.class);
		float xOffset = sidebarLeft.getPosition().getWidth();
		selectedButton = SystemViewButtonType.BUILD_LIST_BUTTON;
		for(int i = 0; i < numButtons; i++) {
            buttons[i] = new TextButton(StringDB.getString(SystemViewButtonType.values()[i].getLabel()), style);
    		Rectangle rect = GameConstants.coordsToRelative(20 + i * 190, 60, 180, 35);
			buttons[i].setBounds(rect.x + xOffset, rect.y, rect.width, rect.height);
			buttons[i].setUserObject(SystemViewButtonType.values()[i]);

			if(!needEnabled(SystemViewButtonType.values()[i]))
				skin.setEnabled(buttons[i], false);

			buttons[i].addListener(new ClickListener() {
				@Override
		        public void clicked(InputEvent event, float x, float y){
					SystemViewButtonType selected = (SystemViewButtonType)event.getListenerActor().getUserObject();
					selectedButton = selected;
					for(int i = 0; i < numButtons; i++)
						if(!needEnabled(SystemViewButtonType.values()[i]))
							skin.setEnabled(buttons[i], false);
						else
							skin.setEnabled(buttons[i], true);
					hide(); //redraw...
					show();
				}
			});
			sidebarLeft.getStage().addActor(buttons[i]);
		}
	}
	private boolean needEnabled(SystemViewButtonType type) {
		if(type == selectedButton)
			return false;
		return true;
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
			StarSystem system = screenManager.getUniverseMap().getStarSystemAt(coord);
			sidebarLeft.setStarSystemInfo(system);
			background.setDrawable(new TextureRegionDrawable(new TextureRegion((Texture)screenManager.getAssetManager().get(menuPath + selectedButton.getBgImage()))));
			buildList.setStarSystem(system);
			productionView.setStarSystem(system);
			if(selectedButton.equals(SystemViewButtonType.BUILD_LIST_BUTTON)) {
				buildList.show();
			} else if(selectedButton.equals(SystemViewButtonType.PRODUCTION_BUTTON)) {
				buildList.drawProduction();
				buildList.drawAssemblyList(true);
				productionView.show();
			} else if(selectedButton.equals(SystemViewButtonType.ENERGY_BUTTON)) {
				//TODO:
			} else if(selectedButton.equals(SystemViewButtonType.BUILDING_OVERVIEW_BUTTON)) {
				//TODO:
			} else if(selectedButton.equals(SystemViewButtonType.TRADE_BUTTON)) {
				//TODO:
			}
		}
	}

	@Override
	public void hide() {
		buildList.hide();
		productionView.hide();
	}

	@Override
	public void dispose() {
		sidebarLeft.dispose();
	}
}
