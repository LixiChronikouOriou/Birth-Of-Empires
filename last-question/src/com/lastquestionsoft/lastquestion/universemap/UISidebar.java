package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.InputEvent.Type;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Disposable;
import com.lastquestionsoft.lastquestion.GamePreferences;

public class UISidebar implements Disposable {
	private Stage stage;
    private Skin skin;
    private Texture texture;
    
	public UISidebar(final Rectangle position, String backgroundpath) {
		stage = new Stage();
        skin = new Skin(Gdx.files.internal("data/uiskin.json"));        

        Texture texture = new Texture(Gdx.files.internal(backgroundpath));
        final Image img = new Image(texture);        
        img.setBounds(position.x, position.y, position.width, position.height);
        
        stage.addActor(img);

        if(position.x == 0) { //left sidebar
	        final TextButton button = new TextButton("Enable Grid", skin, "default");
	        
	        button.setWidth(img.getWidth());
	        button.setHeight(20f);
	        button.setPosition(position.x, Gdx.graphics.getHeight() - 40);
	        
	        button.addListener(new ClickListener(){
	            @Override 
	            public void clicked(InputEvent event, float x, float y){
	                GamePreferences.drawGrid = !GamePreferences.drawGrid;
	                if(GamePreferences.drawGrid)
	                	button.setText("Disable Grid");
	                else
	                	button.setText("Enable Grid");
	            }
	        });
	        stage.addActor(button);
        }             
        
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

	@Override
	public void dispose() {
		stage.dispose();
		skin.dispose();
		texture.dispose();
	}
	
	public Stage getStage() {
		return stage;
	}
}
