package com.blotunga.bote.events;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.GamePreferences;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.races.Major;

public abstract class EventScreen extends DefaultScreen {
    protected final Stage stage;
    private final OrthographicCamera camera;
    private final String imagePath;
    protected Skin skin;
    protected EventScreenType type;
    protected String headLine;
    protected String text;
    protected Table headLineTable;
    protected Table textTable;
    protected Major playerRace;
    protected Color normalColor;
    protected Color listMarkTextColor;
    protected TextureParameter textureParam;

    public EventScreen(ResourceManager game, String imageName) {
        this(game, imageName, "", "");
    }

    public EventScreen(ResourceManager game, String imageName, String headLine, String text) {
        super(game);
        this.imagePath = "graphics/events/" + imageName + ".jpg";
        this.headLine = headLine;
        this.text = text;
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        stage = new Stage();
        playerRace = game.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        listMarkTextColor = playerRace.getRaceDesign().clrListMarkTextColor;

        camera = new OrthographicCamera(w, h);
        camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
        camera.update();

        stage.getViewport().setCamera(camera);

        textureParam = new TextureParameter();
        textureParam.genMipMaps = game.getGameSettings().useMipMaps;
        textureParam.minFilter = game.getGameSettings().useMipMaps ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear;
        textureParam.magFilter = TextureFilter.Linear;

        skin = new Skin(Gdx.files.internal(GameConstants.UISKIN_PATH)); //can't use the one in the assetManager because we might go under with it

        BitmapFont mediumFont = game.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 50);
        mediumFont.setFixedWidthGlyphs("1234567890");
        mediumFont.setUseIntegerPositions(true);
        skin.add("mediumFont", mediumFont, BitmapFont.class);

        BitmapFont normalFont = game.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 45);
        normalFont.setFixedWidthGlyphs("1234567890");
        normalFont.setUseIntegerPositions(true);
        skin.add("normalFont", normalFont, BitmapFont.class);

        BitmapFont largeFont = game.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 40);
        largeFont.setFixedWidthGlyphs("1234567890");
        largeFont.setUseIntegerPositions(true);
        skin.add("largeFont", largeFont, BitmapFont.class);

        BitmapFont xlFont = game.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 30);
        xlFont.setFixedWidthGlyphs("1234567890");
        xlFont.setUseIntegerPositions(true);
        skin.add("xlFont", xlFont, BitmapFont.class);

        BitmapFont xxlFont = game.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 25);
        xxlFont.setFixedWidthGlyphs("1234567890");
        xxlFont.setUseIntegerPositions(true);
        skin.add("xxlFont", xxlFont, BitmapFont.class);

        BitmapFont hugeFont = game.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 20);
        hugeFont.setFixedWidthGlyphs("1234567890");
        hugeFont.setUseIntegerPositions(true);
        skin.add("hugeFont", hugeFont, BitmapFont.class);

        headLineTable = new Table();
        headLineTable.align(Align.center);
        headLineTable.setSkin(skin);
        headLineTable.setTouchable(Touchable.disabled);

        textTable = new Table();
        textTable.align(Align.center);
        textTable.setSkin(skin);
        textTable.setTouchable(Touchable.disabled);

        game.getAssetManager().load(imagePath, Texture.class, textureParam);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(1 / 30.0f);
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
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("x = " + x + " ,y = " + y);
                ScreenManager screenManager = (ScreenManager) game;
                EventScreen screen = screenManager.getRaceController().getPlayerRace().getEmpire().firstEvent();
                if (type != EventScreenType.EVENT_SCREEN_TYPE_GAME_OVER
                        && type != EventScreenType.EVENT_SCREEN_TYPE_VICTORY) {
                    if (screen != null)
                        screenManager.setScreen(screen);
                    else {
                        ViewTypes nextView = game.getClientWorker().getNextActiveView(playerRace.getRaceId());
                        if (nextView != ViewTypes.NULL_VIEW) {
                            DefaultScreen scr = ((ScreenManager) game).setView(nextView);
                            if (nextView == ViewTypes.EMPIRE_VIEW)
                                ((ScreenManager) game).setSubMenu(scr, 0);
                        }
                        screenManager.getSoundManager().playMessages();
                    }
                } else {
                    screenManager.unLoadBackgounds();
                    screenManager.clear();
                    screenManager.uninit();
                    ((ScreenManager) game).setView(ViewTypes.MAIN_MENU, false);
                }
            }
        });
        stage.addActor(background);
        stage.addActor(headLineTable);
        stage.addActor(textTable);
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (game.getAssetManager().isLoaded(imagePath))
            game.getAssetManager().unload(imagePath);
        skin.remove("mediumFont", BitmapFont.class);
        skin.remove("normalFont", BitmapFont.class);
        skin.remove("largeFont", BitmapFont.class);
        skin.remove("xlFont", BitmapFont.class);
        skin.remove("xxlFont", BitmapFont.class);
        skin.remove("hugeFont", BitmapFont.class);
        stage.dispose();
        skin.dispose();
    }
}
