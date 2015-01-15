package com.lastquestionsoft.lastquestion.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.galaxy.UniverseRenderer;
import com.lastquestionsoft.lastquestion.races.Major;

public class LoadingScreen extends DefaultScreen {
	private Stage stage;
	private Image loadingFrame;
	private Image loadingBarHidden;
	private Image screenBg;
	private Image loadingBg;
	private float startX, endX;
	private float percent;
	private Actor loadingBar;
	private Label progress;

	public LoadingScreen(ScreenManager gm) {
		super(gm);
	}
	@Override
	public void show() {
		 // Tell the manager to load assets for the loading screen
		game.getAssetManager().load("ui/loading.pack", TextureAtlas.class);
		// Wait until they are finished loading
		game.getAssetManager().finishLoading();
		// Initialize the stage where we will place everything
		stage = new Stage();
		Gdx.input.setInputProcessor(stage);
		// Get our textureatlas from the manager
		TextureAtlas atlas = game.getAssetManager().get("ui/loading.pack", TextureAtlas.class);
		loadingFrame = new Image(atlas.findRegion("loading-frame"));
		loadingBarHidden = new Image(atlas.findRegion("loading-bar-hidden"));
		screenBg = new Image(atlas.findRegion("screen-bg"));
		loadingBg = new Image(atlas.findRegion("loading-frame-bg"));
		// Add the loading bar animation
		Animation anim = new Animation(0.05f, atlas.findRegions("loading-bar-anim") );
		anim.setPlayMode(Animation.PlayMode.LOOP_REVERSED);
		loadingBar = new LoadingBar(anim);
		// Or if you only need a static bar, you can do
		// loadingBar = new Image(atlas.findRegion("loading-bar1"));
		// Add all the actors to the stage
		stage.addActor(screenBg);
		stage.addActor(loadingBar);
		stage.addActor(loadingBg);
		stage.addActor(loadingBarHidden);
		stage.addActor(loadingFrame);
		// Add everything to be loaded, for instance:
		Skin skin = game.getAssetManager().get("data/uiskin.json");
		progress = new Label("", skin);
		stage.addActor(progress);

		Major playerRace = game.getRaceController().getPlayerRace();
		game.getAssetManager().load("data/star/StarMaps.pack", TextureAtlas.class);
		game.getAssetManager().load("ui/" + playerRace.getPrefix() + "ui.pack", TextureAtlas.class);
		game.getAssetManager().load("ui/general_ui.pack", TextureAtlas.class);
		game.getAssetManager().load("data/star/suns.pack", TextureAtlas.class);
		game.getAssetManager().load("data/planets/planets.pack", TextureAtlas.class);
		game.getAssetManager().load("data/ships/ships.pack", TextureAtlas.class);
		game.getAssetManager().load("data/research/research.pack", TextureAtlas.class);
		TextureParameter param = new TextureParameter();
		param.genMipMaps = true;
		param.minFilter = TextureFilter.MipMapLinearLinear;
		param.magFilter = TextureFilter.Linear;
		game.getAssetManager().load("data/galaxy/" + playerRace.getPrefix() + "galaxy.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "intelassignmenu.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "diplomacyV3.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "researchmenu.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "researchV3.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "buildmenu.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "workmenu.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "overviewmenu.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "energymenu.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "systrademenu.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "newsovmenu.jpg", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "menuV2.png", Texture.class, param);
		game.getAssetManager().load("data/backgrounds/" + playerRace.getPrefix() + "galaxyV3.png", Texture.class, param);

		game.getAssetManager().load("ui/shipselect.png", Texture.class, param);
		game.getAssetManager().load("ui/shippath.png", Texture.class, param);
		game.getAssetManager().load("ui/listselect.png", Texture.class, param);
		game.getAssetManager().load("ui/workerselect.png", Texture.class, param);
		game.getAssetManager().load("ui/line.png", Texture.class, param);
	}
   @Override
    public void resize(int width, int height) {
        // Set our screen to always be XXX x 480 in size
        width = Gdx.graphics.getWidth();
        height = Gdx.graphics.getHeight();
        stage.getViewport().update(width , height, false);

        // Make the background fill the screen
        screenBg.setSize(width, height);

        // Place the loading frame in the middle of the screen
        loadingFrame.setX((stage.getWidth() - loadingFrame.getWidth()) / 2);
        loadingFrame.setY((stage.getHeight() - loadingFrame.getHeight()) / 2);

        // Place the loading bar at the same spot as the frame, adjusted a few px
        loadingBar.setX(loadingFrame.getX() + 15);
        loadingBar.setY(loadingFrame.getY() + 5);

        // Place the image that will hide the bar on top of the bar, adjusted a few px
        loadingBarHidden.setX(loadingBar.getX() + 35);
        loadingBarHidden.setY(loadingBar.getY() - 3);
        // The start position and how far to move the hidden loading bar
        startX = loadingBarHidden.getX();
        endX = 440;

		progress.setPosition(loadingBar.getX(), loadingBar.getY());

        // The rest of the hidden bar
        loadingBg.setSize(450, 50);
        loadingBg.setX(loadingBarHidden.getX() + 30);
        loadingBg.setY(loadingBarHidden.getY() + 3);
    }
   @Override
   public void render(float delta) {
       // Clear the screen
       Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

       if (game.getAssetManager().update()) { // Load some, will return true if done loading
    	   ((ScreenManager)game).showScreen(UniverseRenderer.class);
    	   this.dispose();
       }

       // Interpolate the percentage to make it more smooth
       percent = Interpolation.linear.apply(percent, game.getAssetManager().getProgress(), 0.1f);
       progress.setText(Math.round(percent * 10000)/100.0f + "%");
       progress.setPosition(loadingFrame.getX() + loadingFrame.getWidth()/2 - progress.getTextBounds().width/2, loadingFrame.getY() + loadingFrame.getHeight()/2  - progress.getTextBounds().height/2);

       // Update positions (and size) to match the percentage
       loadingBarHidden.setX(startX + endX * percent);
       loadingBg.setX(loadingBarHidden.getX() + 30);
       loadingBg.setWidth(450 - 450 * percent);
       loadingBg.invalidate();

       // Show the loading screen
       stage.act();
       stage.draw();
   }
   @Override
   public void hide() {
       // Dispose the loading assets as we no longer need them
       game.getAssetManager().unload("ui/loading.pack");
   }
}
