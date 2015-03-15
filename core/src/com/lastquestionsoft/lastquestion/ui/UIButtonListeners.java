package com.lastquestionsoft.lastquestion.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.ui.screens.UniverseRenderer;

public class UIButtonListeners extends ClickListener{
	private Class<?> screenClass;
	public UIButtonListeners(Class<?> screenClass) {
		this.screenClass = screenClass;
	}
	@Override
    public void clicked(InputEvent event, float x, float y){
        TextButton button = (TextButton)event.getListenerActor();
        if(!button.isDisabled()) {
            final ScreenManager manager = (ScreenManager) event.getListenerActor().getUserObject();
            Gdx.app.postRunnable(new Runnable() {
                @Override
                public void run() {
                    DefaultScreen screen = manager.showScreen(screenClass);
                    if (screenClass == UniverseRenderer.class) {
                        ((UniverseRenderer) screen).showPlanets(true);
                    }
                }
            });
        }
    }
	static class EndTurnButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
            TextButton button = (TextButton)event.getListenerActor();
            if(!button.isDisabled()) {
                ScreenManager manager = (ScreenManager) event.getListenerActor().getUserObject();
                manager.getUniverseMap().processTurn();
            }
        }
	}
}