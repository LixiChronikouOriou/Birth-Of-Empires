package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputEvent.Type;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Disposable;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.DynamicTextureManager;

public class UISidebar implements Disposable {
	protected Stage stage;
	protected Rectangle position;
    protected Skin skin;
    private Texture texture;
    protected StarSystem starsystemInfo;
    protected static ScreenManager screenManager; //we need this reference to change the screen when an UI action requires it
    protected Screen parent;

	public UISidebar(final Rectangle position, String backgroundpath, ScreenManager screenManager, Screen parent, boolean transparent) {
		this.position = position;
		this.parent = parent;
		UISidebar.screenManager = screenManager;
		stage = new Stage();
        skin = new Skin(Gdx.files.internal("data/uiskin.json"));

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

        		if(event.getType() == Type.scrolled)
        			return false;
        		else {
        			event.toCoordinates(event.getListenerActor(), tmpCoords);
        			if(position.contains(tmpCoords)){
        				//System.out.println("handling!!! " + e.toString() + "x = " + tmpCoords.x + "y = " + tmpCoords.y + "posx = " + position.x);
        				return true;
        			} else
        				return false;
        		}
        	}
        });
    }
	public void setBackground(String backgroundpath) {
    	texture = new Texture(Gdx.files.internal(backgroundpath));
        texture.setFilter(TextureFilter.Linear, TextureFilter.Linear);
    	TextureRegion tr = new TextureRegion(texture);
    	final Image img = new Image(tr);
    	img.setBounds(position.x, position.y, position.width, position.height);

    	stage.addActor(img);
	}
	public void setStarSystemInfo(StarSystem starsystemInfo) {
		this.starsystemInfo = starsystemInfo;
		//System.out.println(starsystemInfo.getName());
	}

	@Override
	public void dispose() {
		stage.dispose();
		skin.dispose();
		texture.dispose();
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
