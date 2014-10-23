package com.lastquestionsoft.lastquestion.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScalingViewport;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.races.Major;

public class MainMenu extends DefaultScreen{
	private final Texture texture;
	private final Stage stage;
	private final Skin skin;
	private final Table table;
	private final Image backImg;
	private final Array<TextButton> buttonArray;
	private final int numButtons = 3;
	final private String buttonText[] = {"New Game"
								  		 ,"Load Game"
								  		 ,"Exit"};
	private final Array<TextButton> raceSelector;

	public MainMenu(ScreenManager screenManager) {
		super(screenManager);
		final ScreenManager sm = screenManager;

		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();

		stage = new Stage();
		Gdx.input.setInputProcessor(stage);
		stage.setViewport(new ScalingViewport(Scaling.stretch, w, h));

        texture = getResourceManager().getAssetManager().get("data/mainmenu.jpg");

        skin = sm.getAssetManager().get("data/uiskin.json");
        TextButtonStyle style = skin.get("default", TextButtonStyle.class);

        style.font = screenManager.getScaledFont();
        TextButtonStyle disabledStyle = new TextButtonStyle(style);
        disabledStyle.fontColor = Color.BLACK;
        disabledStyle.downFontColor = Color.BLACK;
        disabledStyle.down = style.up;
        skin.add("default-disabled", disabledStyle);

    	table = new Table();
    	backImg = new Image(new TextureRegionDrawable(new TextureRegion(texture)));
    	backImg.setBounds(0, 0, w, h);
    	stage.addActor(backImg);

    	table.setBounds(0, 0, w, h);
    	buttonArray = new Array<TextButton>();
    	for(int i = 0 ; i < numButtons; i++)
    	{
        	stage.addActor(table);
    		TextButton tb = new TextButton(buttonText[i], skin);
    		tb.setName(buttonText[i]);
    		tb.addListener(new ChangeListener() {

				@Override
				public void changed(ChangeEvent event, Actor actor) {
					System.out.println(actor.getName());
					if(actor.getName() == "Exit") {
						Gdx.app.exit();
					}
					if(actor.getName() == "New Game") {
						showRaceSelection();
					}
                    if(actor.getName() == "Load Game") {
                        GamePreferences.gameLoaded = true;
						DefaultScreen loadingScreen = new LoadingScreen(sm);
						sm.addScreen(loadingScreen, true);
						sm.setScreen(loadingScreen);
						sm.saveInputProcessor(loadingScreen, loadingScreen.getInputProcessor());
						dispose();
                    }
				}
			});

    		buttonArray.add(tb);
    		table.add(tb).width(Gdx.graphics.getWidth()/4.3f).height(Gdx.graphics.getHeight()/14.4f).pad(Gdx.graphics.getHeight()/14.4f);
        	table.row();
    	}

    	raceSelector = new Array<TextButton>();
    	for(int i = 0; i < sm.getRaceController().getMajors().size; i++) {
    		Major race = sm.getRaceController().getMajors().getValueAt(i);
    		TextButton rb = new TextButton(race.getEmpireName(), skin);
    		rb.setUserObject(race.getRaceId());
    		rb.align(Align.left);
    		rb.addListener(new ActorGestureListener() {
    			@Override
    			public void tap(InputEvent event, float x, float y, int count, int button) {
    				GamePreferences.playerRace = (String)event.getListenerActor().getUserObject();
//    	    		TextureAtlas raceAtlas = sm.getAssetManager().get("data/races/majors.pack");
//    	    		rb.setBackground(new TextureRegionDrawable(raceAtlas.findRegion(race.getGraphicFileName())));
    				//TODO:
    				if(count >= 2) {
						DefaultScreen loadingScreen = new LoadingScreen(sm);
						sm.addScreen(loadingScreen, true);
						sm.setScreen(loadingScreen);
						sm.saveInputProcessor(loadingScreen, loadingScreen.getInputProcessor());
						dispose();
    				}
    			}
    		});
    		raceSelector.add(rb);
    	}
	}
	public void showRaceSelection() {
		table.clear();
		for(TextButton tb : raceSelector) {
			table.add(tb).align(Align.left).width(Gdx.graphics.getWidth()/4.3f).height(Gdx.graphics.getHeight()/14.4f).pad(Gdx.graphics.getHeight()/50);
			table.row();
		}
		table.setBounds(0, 0, Gdx.graphics.getWidth()/3, Gdx.graphics.getHeight());
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
		stage.draw();
		stage.getBatch().begin();
		table.draw(stage.getBatch(), delta);
		stage.getBatch().end();
	}

	@Override
	public void dispose() {
		System.out.println("Dispose mainmenu");
		stage.dispose();
	}

	@Override
	public void resize (int width, int height) {
		stage.getViewport().update(width, height, true);
	}

	@Override
	public void show() {
		// TODO Auto-generated method stub

	}

	@Override
	public void hide() {
		// TODO Auto-generated method stub

	}
}
