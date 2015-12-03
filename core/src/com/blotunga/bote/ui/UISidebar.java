package com.blotunga.bote.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.starsystem.StarSystem;
import com.blotunga.bote.utils.DynamicTextureManager;
import com.blotunga.bote.utils.IntPoint;

public class UISidebar implements Disposable {
    protected Stage stage;
    protected Rectangle position;
    protected Skin skin;
    private Texture texture;
    protected StarSystem starsystemInfo;
    protected ScreenManager screenManager; //we need this reference to change the screen when an UI action requires it
    protected BitmapFont normalFont;
    private TextureRegion blackTex;
    private Image blackBg;
    protected Image bgImage;

    public UISidebar(final Rectangle position, String backgroundpath, ScreenManager screenManager, boolean transparent) {
        this.position = position;
        this.screenManager = screenManager;
        stage = new Stage();
        skin = new Skin(Gdx.files.internal(GameConstants.UISKIN_PATH)); //can't use the one in the assetManager because we might go under with it
        Major playerRace = screenManager.getRaceController().getPlayerRace();

        normalFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 45);
        normalFont.setFixedWidthGlyphs("1234567890");
        normalFont.setUseIntegerPositions(true);
        skin.add("normalFont", normalFont, BitmapFont.class);

        BitmapFont mediumFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName,
                Gdx.graphics.getHeight() / 50);
        mediumFont.setFixedWidthGlyphs("1234567890");
        mediumFont.setUseIntegerPositions(true);
        skin.add("mediumFont", mediumFont, BitmapFont.class);

        BitmapFont smallFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName,
                Gdx.graphics.getHeight() / 55);
        smallFont.setFixedWidthGlyphs("1234567890");
        smallFont.setUseIntegerPositions(true);
        skin.add("smallFont", smallFont, BitmapFont.class);

        BitmapFont hugeFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName,
                Gdx.graphics.getHeight() / 20);
        hugeFont.setFixedWidthGlyphs("1234567890");
        hugeFont.setUseIntegerPositions(true);
        skin.add("hugeFont", hugeFont, BitmapFont.class);

        BitmapFont largeFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName,
                Gdx.graphics.getHeight() / 40);
        largeFont.setFixedWidthGlyphs("1234567890");
        largeFont.setUseIntegerPositions(true);
        skin.add("largeFont", largeFont, BitmapFont.class);

        BitmapFont xlFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName,
                Gdx.graphics.getHeight() / 30);
        xlFont.setFixedWidthGlyphs("1234567890");
        xlFont.setUseIntegerPositions(true);
        skin.add("xlFont", xlFont, BitmapFont.class);

        BitmapFont xxlFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName,
                Gdx.graphics.getHeight() / 25);
        xxlFont.setFixedWidthGlyphs("1234567890");
        xxlFont.setUseIntegerPositions(true);
        skin.add("xxlFont", xxlFont, BitmapFont.class);

        TextureAtlas buttonAtlas = screenManager.getAssetManager().get(
                "graphics/ui/" + playerRace.getPrefix() + "ui.pack");
        if (!skin.has("button_small", Sprite.class)) {
            TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "button_small"));
            buttonTex.getTexture().setFilter(screenManager.getGameSettings().useMipMaps ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("button_small", new Sprite(buttonTex));
        }
        if (!skin.has("buttonminus", Sprite.class)) {
            TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonminus"));
            buttonTex.getTexture().setFilter(screenManager.getGameSettings().useMipMaps ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("buttonminus", new Sprite(buttonTex));
            buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonminusa"));
            buttonTex.getTexture().setFilter(screenManager.getGameSettings().useMipMaps ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("buttonminusa", new Sprite(buttonTex));
        }
        if (!skin.has("buttonplus", Sprite.class)) {
            TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonplus"));
            buttonTex.getTexture().setFilter(screenManager.getGameSettings().useMipMaps ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("buttonplus", new Sprite(buttonTex));
            buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonplusa"));
            buttonTex.getTexture().setFilter(screenManager.getGameSettings().useMipMaps ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("buttonplusa", new Sprite(buttonTex));
        }

        if (!skin.has("small-buttons", TextButtonStyle.class)) {
            TextButtonStyle styleSmall = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
            styleSmall.font = skin.getFont("mediumFont");
            styleSmall.fontColor = playerRace.getRaceDesign().clrSmallBtn;
            styleSmall.disabledFontColor = Color.DARK_GRAY;
            styleSmall.up = skin.getDrawable("button_small");
            styleSmall.down = skin.newDrawable("button_small", Color.LIGHT_GRAY);
            styleSmall.over = skin.newDrawable("button_small");
            styleSmall.disabled = skin.newDrawable("button_small", Color.DARK_GRAY);
            skin.add("small-buttons", styleSmall);
        }

        if (!transparent) {
            blackBg = new Image();
            stage.addActor(blackBg);
            blackBg.setBounds(position.x, position.y, position.width, position.height);
            Pixmap blackpixmap = new Pixmap((int) position.width, (int) position.height, Format.RGBA8888);
            blackpixmap.setColor(0, 0, 0, 1f);
            blackpixmap.fill();
            blackTex = new TextureRegion(new Texture(blackpixmap));
            DynamicTextureManager.register(blackTex, blackpixmap);
            blackBg.setDrawable(new TextureRegionDrawable(blackTex));
        }

        bgImage = new Image();
        stage.addActor(bgImage);
        bgImage.setBounds(position.x, position.y, position.width, position.height);

        if (!backgroundpath.isEmpty()) {
            setBackground(backgroundpath);
        }

        //Global capture events, don't let other stages process events where the UI is drawn
        stage.addListener(new InputListener() {
            @Override
            public boolean handle(Event e) {
                if (!(e instanceof InputEvent))
                    return false;
                InputEvent event = (InputEvent) e;
                Vector2 tmpCoords = new Vector2();

                event.toCoordinates(event.getListenerActor(), tmpCoords);
                if (position.contains(tmpCoords)) {
                    //System.out.println("handling!!! " + e.toString() + "x = " + tmpCoords.x + "y = " + tmpCoords.y + "posx = " + position.x);
                    return true;
                } else
                    return false;
            }
        });
    }

    public void setBackground(String backgroundpath) {
        TextureRegion tr = new TextureRegion((Texture) screenManager.getAssetManager().get(
                "graphics/backgrounds/" + backgroundpath + ".png"));

        //hack because for example the Omega texture is rotated the wrong way
        if (tr.getRegionHeight() < tr.getRegionWidth()) {
            float oldWidth = bgImage.getWidth();
            float oldHeight = bgImage.getHeight();
            bgImage.setOrigin(0, oldHeight);
            bgImage.setRotation(270);
            bgImage.setWidth(oldHeight);
            bgImage.setHeight(oldWidth);
            bgImage.setX(bgImage.getX() + oldHeight);
        }
        bgImage.setDrawable(new TextureRegionDrawable(tr));
    }

    public void setStarSystemInfo(StarSystem starsystemInfo) {
        this.starsystemInfo = starsystemInfo;
    }

    public IntPoint getStarSystemCoord() {
        if (starsystemInfo != null)
            return new IntPoint(starsystemInfo.getCoordinates());
        else
            return new IntPoint();
    }

    @Override
    public void dispose() {
        DynamicTextureManager.getPixmap(blackTex).dispose();
        DynamicTextureManager.unregister(blackTex);
        skin.remove("normalFont", BitmapFont.class); //these should not be in the skin as they are freed from the assetManager
        skin.remove("mediumFont", BitmapFont.class);
        skin.remove("smallFont", BitmapFont.class);
        skin.remove("hugeFont", BitmapFont.class);
        skin.remove("largeFont", BitmapFont.class);
        skin.remove("xlFont", BitmapFont.class);
        skin.remove("xxlFont", BitmapFont.class);
        skin.dispose();
        stage.dispose();
    }

    public Stage getStage() {
        return stage;
    }

    public void setPosition(Rectangle position) {
        this.position = position;
    }

    public Skin getSkin() {
        return skin;
    }

    public Texture getTexture() {
        return texture;
    }

    public Rectangle getPosition() {
        return position;
    }
}
