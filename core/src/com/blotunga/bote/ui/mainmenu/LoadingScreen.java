package com.blotunga.bote.ui.mainmenu;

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
import com.badlogic.gdx.utils.Align;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ui.screens.UniverseRenderer;
import com.blotunga.bote.utils.DynamicTextureManager;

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
        Gdx.graphics.setContinuousRendering(true);
        DynamicTextureManager.clear();
        // Tell the manager to load assets for the loading screen
        game.getAssetManager().load("graphics/ui/loading.pack", TextureAtlas.class);
        // Wait until they are finished loading
        game.getAssetManager().finishLoading();
        // Initialize the stage where we will place everything
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        // Get our textureatlas from the manager
        TextureAtlas atlas = game.getAssetManager().get("graphics/ui/loading.pack", TextureAtlas.class);
        loadingFrame = new Image(atlas.findRegion("loading-frame"));
        loadingBarHidden = new Image(atlas.findRegion("loading-bar-hidden"));
        screenBg = new Image(atlas.findRegion("screen-bg"));
        loadingBg = new Image(atlas.findRegion("loading-frame-bg"));
        // Add the loading bar animation
        Animation anim = new Animation(0.05f, atlas.findRegions("loading-bar-anim"));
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
        Skin skin = game.getAssetManager().get(GameConstants.UISKIN_PATH);
        progress = new Label("", skin);
        stage.addActor(progress);

        Major playerRace = game.getRaceController().getPlayerRace();
        String path = "graphics/star/StarMaps.pack";
        if(!game.getAssetManager().isLoaded(path))
            game.getAssetManager().load(path, TextureAtlas.class);
        game.getAssetManager().load("graphics/star/StarMaps.pack", TextureAtlas.class);
        for (int i = 0; i < game.getRaceController().getMajors().size; i++) {
            Major major = game.getRaceController().getMajors().getValueAt(i);
            path = "graphics/ui/" + major.getPrefix() + "ui.pack";
            if (!game.getAssetManager().isLoaded(path))
                game.getAssetManager().load(path, TextureAtlas.class);
        }
        path = "graphics/ui/general_ui.pack";
        if(!game.getAssetManager().isLoaded(path))
            game.getAssetManager().load(path, TextureAtlas.class);
        TextureParameter param = new TextureParameter();
        param.genMipMaps = game.useMipMaps();
        param.minFilter = game.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear;
        param.magFilter = TextureFilter.Linear;
        game.getAssetManager().load("graphics/backgrounds/" + playerRace.getPrefix() + "menuV2.png", Texture.class,
                param);
        game.getAssetManager().load("graphics/backgrounds/" + playerRace.getPrefix() + "galaxyV3.png", Texture.class,
                param);
        game.getAssetManager().load(
                "graphics/galaxy/" + game.getGameSettings().backgroundMod + playerRace.getPrefix() + "galaxy.jpg",
                Texture.class, param);

        if (!game.getGameSettings().isLowMemProfile()) { //preload backgrounds
            path = "graphics/backgrounds/" + playerRace.getPrefix();
            game.getAssetManager().load(path + "buildmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "diploinmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "emptyur" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "intelassignmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "intelsabmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "newsovmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "shipovmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "trademenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "urmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "demomenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "diplomacyV3" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "energymenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "intelattackmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "intelspymenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "overviewmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "systemovmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "tradetransfermenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "victorymenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "designmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "diplooutmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "fleetmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "intelinfomenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "researchmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "systrademenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "tradeV3" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "diploinfomenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "emptyscreen" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "intelreportmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "monopolmenu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "researchV3" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "top5menu" + ".jpg", Texture.class, param);
            game.getAssetManager().load(path + "transportmenu" + ".jpg", Texture.class, param);
        }

        if (!game.getAssetManager().isLoaded("graphics/ui/shipselect.png"))
            game.getAssetManager().load("graphics/ui/shipselect.png", Texture.class, param);
        if (!game.getAssetManager().isLoaded("graphics/ui/shippath.png"))
            game.getAssetManager().load("graphics/ui/shippath.png", Texture.class, param);
        if (!game.getAssetManager().isLoaded("graphics/ui/listselect.png"))
            game.getAssetManager().load("graphics/ui/listselect.png", Texture.class, param);
        if (!game.getAssetManager().isLoaded("graphics/ui/workerselect.png"))
            game.getAssetManager().load("graphics/ui/workerselect.png", Texture.class, param);
        if (!game.getAssetManager().isLoaded("graphics/ui/line.png"))
            game.getAssetManager().load("graphics/ui/line.png", Texture.class, param);
    }

    @Override
    public void resize(int width, int height) {
        // Set our screen to always be XXX x 480 in size
        width = Gdx.graphics.getWidth();
        height = Gdx.graphics.getHeight();
        stage.getViewport().update(width, height, false);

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
            ((ScreenManager) game).showScreen(UniverseRenderer.class);
            this.dispose();
        }

        // Interpolate the percentage to make it more smooth
        percent = Interpolation.linear.apply(percent, game.getAssetManager().getProgress(), 0.1f);
        progress.setText(Math.round(percent * 10000) / 100.0f + "%");
        progress.setBounds(loadingFrame.getX(), loadingFrame.getY(), loadingFrame.getWidth(), loadingFrame.getHeight());
        progress.setAlignment(Align.center);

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
        Gdx.graphics.setContinuousRendering(false);
    }

    @Override
    public void dispose() {
        Gdx.app.postRunnable(new Runnable() {
            private final Runnable _self = this;
            private int counter = 10;

            @Override
            public void run() {
                if (counter-- > 0) {
                    Gdx.app.postRunnable(_self);
                    return;
                }
                // Dispose the loading assets as we no longer need them
                if (game.getAssetManager().isLoaded("graphics/ui/loading.pack"))
                    game.getAssetManager().unload("graphics/ui/loading.pack");
            }
        });
    }
}
