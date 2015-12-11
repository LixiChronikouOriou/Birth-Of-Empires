package com.blotunga.bote.events;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.GamePreferences;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;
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
    private TextButton okButton;
    //tooltip
    protected Color tooltipHeaderColor;
    protected Color tooltipTextColor;
    protected String tooltipHeaderFont = "xlFont";
    protected String tooltipTextFont = "largeFont";
    protected Texture tooltipTexture;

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

        tooltipTexture = game.getAssetManager().get("graphics/ui/workerselect.png");
        tooltipHeaderColor = game.getRaceController().getPlayerRace().getRaceDesign().clrListMarkTextColor;
        tooltipTextColor = game.getRaceController().getPlayerRace().getRaceDesign().clrNormalText;

        camera = new OrthographicCamera(w, h);
        camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
        camera.update();

        stage.getViewport().setCamera(camera);

        textureParam = new TextureParameter();
        textureParam.genMipMaps = game.useMipMaps();
        textureParam.minFilter = game.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear;
        textureParam.magFilter = TextureFilter.Linear;

        skin = new Skin(Gdx.files.internal(GameConstants.UISKIN_PATH)); //can't use the one in the assetManager because we might go under with it

        //---- init buttons ----
        TextureAtlas buttonAtlas = game.getAssetManager().get("graphics/ui/" + playerRace.getPrefix() + "ui.pack");
        TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "button"));
        buttonTex.getTexture().setFilter(game.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
        skin.add("background", new Sprite(buttonTex));
        buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttoni"));
        buttonTex.getTexture().setFilter(game.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
        skin.add("backgroundi", new Sprite(buttonTex));
        buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttona"));
        buttonTex.getTexture().setFilter(game.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
        skin.add("backgrounda", new Sprite(buttonTex));
        TextButtonStyle buttonStyle = skin.get("default", TextButtonStyle.class);
        buttonStyle.font = game.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 32);
        buttonStyle.fontColor = playerRace.getRaceDesign().clrLargeBtn;
        buttonStyle.up = skin.getDrawable("background");
        buttonStyle.down = skin.getDrawable("backgroundi");
        buttonStyle.over = skin.getDrawable("backgrounda");
        //--- init disabled style
        TextButtonStyle disabledStyle = new TextButtonStyle(buttonStyle);
        disabledStyle.up = skin.getDrawable("backgroundi");
        disabledStyle.fontColor = Color.BLACK;
        disabledStyle.downFontColor = Color.BLACK;
        disabledStyle.down = skin.getDrawable("backgroundi");
        disabledStyle.over = skin.getDrawable("backgroundi");
        skin.add("default-disabled", disabledStyle);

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
        stage.addActor(background);
        stage.addActor(headLineTable);
        stage.addActor(textTable);

        TextButtonStyle style = skin.get("default", TextButtonStyle.class);
        okButton = new TextButton(StringDB.getString("BTN_OKAY"), style);
        Rectangle rect = GameConstants.coordsToRelative(630, 40, 170, 35);
        okButton.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        okButton.addListener(new ClickListener() {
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
        stage.addActor(okButton);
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
