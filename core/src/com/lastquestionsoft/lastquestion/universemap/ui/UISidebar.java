package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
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
import com.lastquestionsoft.lastquestion.universemap.StarSystem;

public class UISidebar implements Disposable {
	protected Stage stage;
	protected Rectangle position;
    protected Skin skin;
    private Texture texture;
    protected StarSystem starsystemInfo;
    private static ScreenManager screenManager; //we need this reference to change the screen when an UI action requires it
    protected Screen parent;

	public UISidebar(final Rectangle position, String backgroundpath, ScreenManager screenManager, Screen parent) {
		this.position = position;
		this.parent = parent;
		UISidebar.screenManager = screenManager;
		stage = new Stage();
        skin = new Skin(Gdx.files.internal("data/uiskin.json"));

        texture = new Texture(Gdx.files.internal(backgroundpath));
        final Image img = new Image(texture);
        img.setBounds(position.x, position.y, position.width, position.height);

        stage.addActor(img);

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
