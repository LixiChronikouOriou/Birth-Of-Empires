package com.lastquestionsoft.lastquestion.events;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.ScreenManager;

public abstract class EventScreen extends DefaultScreen {
	private final Stage stage;
	private final OrthographicCamera camera;
	private final String imagePath;

	public EventScreen(ResourceManager game, String imageName) {
		super(game);
		this.imagePath = "data/events/"+imageName+".jpg";
		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();
		stage = new Stage();

		camera = new OrthographicCamera(w, h);
		camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
		camera.update();

		stage.getViewport().setCamera(camera);

		TextureParameter param = new TextureParameter();
		param.genMipMaps = true;
		param.minFilter = TextureFilter.MipMapLinearLinear;
		param.magFilter = TextureFilter.Linear;

		game.getAssetManager().load(imagePath, Texture.class, param);
	}
	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1f);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
		stage.act(1/30.0f);
		stage.draw();
	}
	@Override
	public void show() {
		setInputProcessor(stage);
		// Wait until they are finished loading
		game.getAssetManager().finishLoading();
		Image background = new Image(game.getAssetManager().get(imagePath, Texture.class));
		background.setBounds(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
		background.addListener(new ClickListener() {
			@Override
			public void clicked (InputEvent event, float x, float y) {
				((ScreenManager)game).setView(game.getUniverseMap().getNextActiveView());
			}
		});
		stage.addActor(background);
	}
	@Override
	public void resize (int width, int height) {
		stage.getViewport().update(width, height, true);
	}
	@Override
	public void hide() {
	}
	@Override
	public void dispose() {
       game.getAssetManager().unload(imagePath);
	}
}
