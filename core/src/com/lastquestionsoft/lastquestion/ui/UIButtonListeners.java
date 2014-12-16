package com.lastquestionsoft.lastquestion.ui;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class UIButtonListeners extends ClickListener{
	private Class<?> screenClass;
	public UIButtonListeners(Class<?> screenClass) {
		this.screenClass = screenClass;
	}
	@Override
    public void clicked(InputEvent event, float x, float y){
    	UISidebar.getScreenManager().showScreen(screenClass);
    }

	static class EndTurnButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("EndTurnButtonListener click");
        	UISidebar.getScreenManager().getUniverseMap().processTurn();
        }
	}
}