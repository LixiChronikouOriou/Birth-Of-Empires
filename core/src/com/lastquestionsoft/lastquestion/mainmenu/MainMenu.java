package com.lastquestionsoft.lastquestion.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScalingViewport;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.galaxy.UniverseRenderer;

public class MainMenu extends DefaultScreen{
	private final OrthographicCamera camera;
	private final Texture texture;
	private final Sprite sprite;
	private final SpriteBatch batch;
	private final Stage stage;
	private final Skin skin;
	private final Table table;
	private final Array<TextButton> buttonArray;
	private final int numButtons = 3;
	final private String buttonText[] = {"New Game"
								  		 ,"Load Game"
								  		 ,"Exit"};

	public MainMenu(ScreenManager screenManager) {
		super(screenManager);
		final ScreenManager sm = screenManager;

		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();

		camera = new OrthographicCamera(1, h/w);
		batch = new SpriteBatch();
		stage = new Stage();
		Gdx.input.setInputProcessor(stage);
		stage.setViewport(new ScalingViewport(Scaling.stretch, w, h));

        texture = new Texture(Gdx.files.internal("data/mainmenu.png"));
        TextureRegion region = new TextureRegion(texture, 0, 0, 1650, 1050);

		sprite = new Sprite(region);
		sprite.setSize(1.0f, 1.0f * sprite.getHeight() / sprite.getWidth());
		sprite.setOrigin(sprite.getWidth()/2, sprite.getHeight()/2);
		sprite.setPosition(-sprite.getWidth()/2, -sprite.getHeight()/2);

        skin = new Skin(Gdx.files.internal("data/uiskin.json"));
        TextButtonStyle style = skin.get("default", TextButtonStyle.class);

        style.font = screenManager.getScaledFont();
        TextButtonStyle disabledStyle = new TextButtonStyle(style);
        disabledStyle.fontColor = Color.BLACK;
        disabledStyle.downFontColor = Color.BLACK;
        disabledStyle.down = style.up;
        skin.add("default-disabled", disabledStyle);

    	table = new Table();
    	table.setFillParent(true);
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
						DefaultScreen universe = new UniverseRenderer(sm);
						sm.addScreen(universe);
						sm.setScreen(universe);
						sm.saveInputProcessor(universe, universe.getInputProcessor());
					}
                    if(actor.getName() == "Load Game") {
                        GamePreferences.gameLoaded = true;
                        DefaultScreen universe = new UniverseRenderer(sm);
                        sm.addScreen(universe);
                        sm.setScreen(universe);
                        sm.saveInputProcessor(universe, universe.getInputProcessor());
                    }
				}
			});

    		buttonArray.add(tb);
    		table.add(tb).width(300).height(50).pad(50);
        	table.row();
    	}
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(1, 1, 1, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		batch.setProjectionMatrix(camera.combined);
		batch.begin();
		sprite.draw(batch);
		batch.end();
		stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
		stage.draw();
		stage.getBatch().begin();
		table.draw(stage.getBatch(), delta);
		stage.getBatch().end();
	}

	@Override
	public void dispose() {
		System.out.println("Dispose this");
		batch.dispose();
		texture.dispose();
		stage.dispose();
		skin.dispose();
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
