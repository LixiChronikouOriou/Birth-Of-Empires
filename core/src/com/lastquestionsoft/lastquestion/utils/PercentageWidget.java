package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;

public class PercentageWidget {
	private int value;
	private ValueChangedEvent valueEventHandler;
	private Button button;

	public PercentageWidget(Skin skin, float width, float height, float pad, int numberOfItems, int min, int max, int initialValue, TextureRegion dr, ValueChangedEvent handler) {
		valueEventHandler = handler;
		value = initialValue;
		Button.ButtonStyle bs  = new Button.ButtonStyle();
		button = new Button(bs);

		TextButtonStyle minusStyle = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
        minusStyle.up = skin.getDrawable("buttonminus");
        minusStyle.down = skin.getDrawable("buttonminusa");
        minusStyle.over = skin.getDrawable("buttonminus");
        TextButton minusButton = new TextButton("", minusStyle);
        minusButton.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
				value--;
				value = Math.max(value, 0);
				valueEventHandler.valueChanged(value);
			}
			@Override
			public boolean longPress(Actor actor, float x, float y) {
				value -= 5;
				value = Math.max(value, 0);
				valueEventHandler.valueChanged(value);
				return true;
			}
        });

        TextButtonStyle plusStyle = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
        plusStyle.up = skin.getDrawable("buttonplus");
        plusStyle.down = skin.getDrawable("buttonplusa");
        plusStyle.over = skin.getDrawable("buttonplus");
        TextButton plusButton = new TextButton("", plusStyle);
        plusButton.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
				value++;
				value = Math.min(value, 100);
				valueEventHandler.valueChanged(value);
			}
			@Override
			public boolean longPress(Actor actor, float x, float y) {
				value += 5;
				value = Math.min(value, 100);
				valueEventHandler.valueChanged(value);
				return true;
			}
        });

        button.add(minusButton).width((int)(width*3)).height((int)(height*1.5f));
        for(int i = 1; i < 101; i+=100/numberOfItems){
        	Sprite sprite = new Sprite(dr);
    		Color color;
    		if(i < value)
    			color = new Color((250 - i*2.5f)/255.0f, (50 + i*2)/255.0f, 0, 1.0f);
    		else
    			color = new Color(75/255.0f, 75/255.0f, 75/255.0f, 1.0f);
    		sprite.setColor(color);
    		Drawable newDrawable = new SpriteDrawable(sprite);
    		Image img = new Image(newDrawable);
    		img.setUserObject(i+(100/numberOfItems)/2);
            img.addListener(new ClickListener() {
    			@Override
    	        public void clicked(InputEvent event, float x, float y){
    				int newPercentage = (Integer)event.getListenerActor().getUserObject();
    				value = newPercentage;
    				valueEventHandler.valueChanged(value);
    			}
            });
    		button.add(img).width((int)width).height((int)height).spaceLeft((int)pad);
        }
        button.add(plusButton).width((int)(width*3)).height((int)height*1.5f).spaceLeft((int)pad);
	}
	public Button getWidget() {
		return button;
	}
}
