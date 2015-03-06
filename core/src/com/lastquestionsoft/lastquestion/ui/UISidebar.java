package com.lastquestionsoft.lastquestion.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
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
import com.badlogic.gdx.utils.Disposable;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.DynamicTextureManager;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class UISidebar implements Disposable {
	protected Stage stage;
	protected Rectangle position;
    protected Skin skin;
    private Texture texture;
    protected StarSystem starsystemInfo;
    protected ScreenManager screenManager; //we need this reference to change the screen when an UI action requires it
    protected Screen parent;
    protected BitmapFont normalFont;
    protected TextureAtlas backgroundAtlas;

	public UISidebar(final Rectangle position, String backgroundpath, ScreenManager screenManager, Screen parent, boolean transparent) {
		this.position = position;
		this.parent = parent;
		this.screenManager = screenManager;
		stage = new Stage();
        skin = new Skin(Gdx.files.internal("graphics/ui/uiskin.json")); //can't use the one in the assetManager because we might go under with it
        Major playerRace = screenManager.getRaceController().getPlayerRace();

		normalFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 45);
		normalFont.setFixedWidthGlyphs("1234567890");
		normalFont.setUseIntegerPositions(true);
        skin.add("normalFont", normalFont, BitmapFont.class);

        BitmapFont mediumFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 50);
        mediumFont.setFixedWidthGlyphs("1234567890");
        mediumFont.setUseIntegerPositions(true);
        skin.add("mediumFont", mediumFont, BitmapFont.class);

        BitmapFont smallFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 55);
        smallFont.setFixedWidthGlyphs("1234567890");
        smallFont.setUseIntegerPositions(true);
        skin.add("smallFont", smallFont, BitmapFont.class);

        BitmapFont hugeFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 20);
        hugeFont.setFixedWidthGlyphs("1234567890");
        hugeFont.setUseIntegerPositions(true);
        skin.add("hugeFont", hugeFont, BitmapFont.class);

        BitmapFont largeFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 40);
        largeFont.setFixedWidthGlyphs("1234567890");
        largeFont.setUseIntegerPositions(true);
        skin.add("largeFont", largeFont, BitmapFont.class);

        BitmapFont xlFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 30);
        xlFont.setFixedWidthGlyphs("1234567890");
        xlFont.setUseIntegerPositions(true);
        skin.add("xlFont", xlFont, BitmapFont.class);

		BitmapFont xxlFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 25);
		xxlFont.setFixedWidthGlyphs("1234567890");
		xxlFont.setUseIntegerPositions(true);
        skin.add("xxlFont", xxlFont, BitmapFont.class);

        backgroundAtlas = screenManager.getAssetManager().get("graphics/backgrounds/" + playerRace.getPrefix() + "backgrounds.pack");

        TextureAtlas buttonAtlas = screenManager.getAssetManager().get("graphics/ui/" + playerRace.getPrefix() + "ui.pack");
        if(!skin.has("button_small", Sprite.class)) {
        	TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "button_small"));
        	buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        	skin.add("button_small", new Sprite(buttonTex));
        }
        if(!skin.has("buttonminus", Sprite.class)) {
			TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonminus"));
	        buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
	        skin.add("buttonminus", new Sprite(buttonTex));
	        buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonminusa"));
	        buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
	        skin.add("buttonminusa", new Sprite(buttonTex));
        }
        if(!skin.has("buttonplus", Sprite.class)) {
			TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonplus"));
	        buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
	        skin.add("buttonplus", new Sprite(buttonTex));
	        buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonplusa"));
	        buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
	        skin.add("buttonplusa", new Sprite(buttonTex));
        }

        if(!skin.has("small-buttons", TextButtonStyle.class)) {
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

        if(!transparent) {
			Pixmap blackpixmap = new Pixmap( (int)position.width, (int)position.height, Format.RGBA8888 );
			blackpixmap.setColor(0, 0, 0, 1f);
			blackpixmap.fill();
			TextureRegion blackTex = new TextureRegion(new Texture(blackpixmap));
			DynamicTextureManager.register(blackTex, blackpixmap);
	    	final Image img = new Image(blackTex);
	    	img.setBounds(position.x, position.y, position.width, position.height);
	    	stage.addActor(img);
        }

        if(!backgroundpath.equals("")) {
        	setBackground(backgroundpath);
        }

        //Global capture events, don't let other stages process events where the UI is drawn
        stage.addListener(new InputListener() {
        	@Override
        	public boolean handle (Event e) {
        		if (!(e instanceof InputEvent)) return false;
        		InputEvent event = (InputEvent)e;
        		Vector2 tmpCoords = new Vector2();

    			event.toCoordinates(event.getListenerActor(), tmpCoords);
    			if(position.contains(tmpCoords)){
    				//System.out.println("handling!!! " + e.toString() + "x = " + tmpCoords.x + "y = " + tmpCoords.y + "posx = " + position.x);
    				return true;
    			} else
    				return false;
        	}
        });
    }
	public void setBackground(String backgroundpath) {
    	TextureRegion tr =  backgroundAtlas.findRegion(backgroundpath);
    	final Image img = new Image(tr);
    	img.setBounds(position.x, position.y, position.width, position.height);

    	stage.addActor(img);
	}
	public void setStarSystemInfo(StarSystem starsystemInfo) {
		this.starsystemInfo = starsystemInfo;
		//System.out.println(starsystemInfo.getName());
	}
	public IntPoint getStarSystemCoord() {
		if(starsystemInfo != null)
			return new IntPoint(starsystemInfo.getCoordinates());
		else
			return new IntPoint();
	}
	@Override
	public void dispose() {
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

	public Skin getSkin(){
		return skin;
	}

	public Texture getTexture() {
		return texture;
	}

	public Rectangle getPosition() {
		return position;
	}

	public TextureAtlas getBackgroundAtlas() {
		return backgroundAtlas;
	}
}
