package com.lastquestionsoft.lastquestion.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Disposable;
import com.lastquestionsoft.lastquestion.GamePreferences;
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
    protected static ScreenManager screenManager; //we need this reference to change the screen when an UI action requires it
    protected Screen parent;
    protected BitmapFont normalFont;

	public UISidebar(final Rectangle position, String backgroundpath, ScreenManager screenManager, Screen parent, boolean transparent) {
		this.position = position;
		this.parent = parent;
		UISidebar.screenManager = screenManager;
		stage = new Stage();
        skin = new Skin(Gdx.files.internal("data/uiskin.json")); //can't use the one in the assetManager because we might go under with it
        Major playerRace = (Major)screenManager.getRaceController().getRace(GamePreferences.playerRace);

		normalFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 45);
		normalFont.setFixedWidthGlyphs("1234567890");
        skin.add("normalFont", normalFont, BitmapFont.class);

        BitmapFont smallFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 55);
        smallFont.setFixedWidthGlyphs("1234567890");
        skin.add("smallFont", smallFont, BitmapFont.class);

        BitmapFont hugeFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 25);
        hugeFont.setFixedWidthGlyphs("1234567890");
        skin.add("hugeFont", hugeFont, BitmapFont.class);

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
    	texture = screenManager.getAssetManager().get(backgroundpath);
    	TextureRegion tr = new TextureRegion(texture);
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
		skin.remove("smallFont", BitmapFont.class);
		skin.remove("hugeFont", BitmapFont.class);
		skin.dispose();
		stage.dispose();
	}

	public Stage getStage() {
		return stage;
	}

	public void setPosition(Rectangle position) {
		this.position = position;
	}

	public static ScreenManager getScreenManager() {
		return screenManager;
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
}
