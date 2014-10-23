package com.lastquestionsoft.lastquestion.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScalingViewport;
import com.esotericsoftware.kryo.io.Input;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.utils.DynamicTextureManager;

import java.io.FileInputStream;
import java.io.IOException;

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
    private TextureAtlas raceAtlas;
    private Image raceImage;
    private Image raceSymbol;
    private Label raceDescription;
    private Pixmap labelBackground;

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
					if(actor.getName().equals("Exit")) {
						Gdx.app.exit();
					}
					if(actor.getName().equals("New Game")) {
						showRaceSelection();
					}
                    if(actor.getName().equals("Load Game")) {
                        GamePreferences.gameLoaded = true;
                        try {
                            Input input = new Input(new FileInputStream(Gdx.files.getLocalStoragePath() + "/savegame.sav"));
                            GamePreferences.gridSizeX = input.readInt();
                            GamePreferences.gridSizeY = input.readInt();
                            GamePreferences.playerRace = input.readString();
                            input.close();
                        } catch (IOException e) {
                            System.out.println("Error reading savegame: ");
                            e.printStackTrace();
                        };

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
        raceAtlas = sm.getAssetManager().get("data/races/majors.pack");
        raceImage = new Image();
        Rectangle rect = GameConstants.coordsToRelative(400, 555, 300, 300);
        raceImage.setBounds(rect.x, rect.y, rect.width, rect.height);
        raceImage.setVisible(false);
        raceSymbol = new Image();
        rect = GameConstants.coordsToRelative(500, 660, 100, 100);
        raceSymbol.setBounds(rect.x, rect.y, rect.width, rect.height);
        raceSymbol.setVisible(false);
        LabelStyle lstyle = new Label.LabelStyle();
        lstyle.font = sm.getScaledFont();
        rect = GameConstants.coordsToRelative(740, 575, 660, 340);
        labelBackground = new Pixmap(660, 340, Format.RGBA8888);
        labelBackground.setColor(new Color(0.1f, 0.1f, 0.1f, 0.5f));
        labelBackground.fill();
        TextureRegion labelTex = new TextureRegion(new Texture(labelBackground));
        DynamicTextureManager.register(labelTex, labelBackground);
        lstyle.background = new TextureRegionDrawable(labelTex);
        raceDescription = new Label("", lstyle);
        raceDescription.setBounds(rect.x, rect.y, rect.width, rect.height);
        raceDescription.setVisible(false);
        stage.addActor(raceImage);
        stage.addActor(raceSymbol);
        stage.addActor(raceDescription);
    	for(int i = 0; i < sm.getRaceController().getMajors().size; i++) {
    		Major race = sm.getRaceController().getMajors().getValueAt(i);
    		TextButton rb = new TextButton(race.getEmpireName(), skin);
    		rb.setUserObject(race.getRaceId());
    		rb.align(Align.left);
    		rb.addListener(new ActorGestureListener() {
    			@Override
    			public void tap(InputEvent event, float x, float y, int count, int button) {
    				GamePreferences.playerRace = (String)event.getListenerActor().getUserObject();
                    Major race = sm.getRaceController().getMajors().get(GamePreferences.playerRace);
                    raceImage.setVisible(true);
                    raceImage.setDrawable(new TextureRegionDrawable(raceAtlas.findRegion(race.getGraphicFileName())));
                    raceDescription.setVisible(true);
                    raceDescription.setWrap(true);
                    raceDescription.setText(race.getDescription());
                    raceSymbol.setVisible(true);
                    raceSymbol.setDrawable(new TextureRegionDrawable(sm.getSymbolTextures(race.getRaceId())));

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
		table.setBounds(0, 0, Gdx.graphics.getWidth()/3.8f, Gdx.graphics.getHeight());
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
	}

	@Override
	public void hide() {
	}
}
