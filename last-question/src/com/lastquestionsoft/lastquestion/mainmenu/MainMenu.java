package com.lastquestionsoft.lastquestion.mainmenu;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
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
import com.lastquestionsoft.lastquestion.universemap.*;

public class MainMenu extends DefaultScreen implements InputProcessor {
	private OrthographicCamera camera;
	private Texture texture;
	private Texture button;
	private Sprite sprite;
	private SpriteBatch batch;
	private Stage stage;
	private Skin skin;
	private Table table;
	private Array<TextButton> buttonArray;
	private int numButtons = 3;
	final private String buttonText[] = {"New Game"
								  		 ,"Load Game"
								  		 ,"Exit"};
	
	public MainMenu(Game game) {
		super(game);
		final Game gm = game;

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
		
        button = new Texture(Gdx.files.internal("ui/menu_button.png"));

    	TextButtonStyle textButtonStyle = new TextButtonStyle();

    	skin = new Skin();
    	skin.add("background", button);
        skin.add("default", new BitmapFont());              
    	textButtonStyle.up = skin.getDrawable("background");
    	textButtonStyle.down = skin.newDrawable("background", Color.DARK_GRAY);
    	textButtonStyle.over = skin.newDrawable("background", Color.LIGHT_GRAY);
    	
    	textButtonStyle.font = skin.getFont("default");
    	textButtonStyle.fontColor = Color.RED;
    	skin.add("default", textButtonStyle);
     
    	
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
						gm.setScreen(new UniverseRenderer(gm));
					}
				}
			});
    		
    		buttonArray.add(tb);
    		table.add(tb).width(button.getWidth()).height(button.getHeight()).pad(button.getHeight()/2);    		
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
		Table.drawDebug(stage);
	}
	
	@Override
	public void dispose() {
		batch.dispose();
		texture.dispose();
		button.dispose();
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

	@Override
	public boolean keyDown(int keycode) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean keyUp(int keycode) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean keyTyped(char character) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean scrolled(int amount) {
		// TODO Auto-generated method stub
		return false;
	}

}
