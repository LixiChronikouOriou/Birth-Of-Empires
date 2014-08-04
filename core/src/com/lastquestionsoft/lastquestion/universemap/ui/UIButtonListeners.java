package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.galaxy.UniverseRenderer;
import com.lastquestionsoft.lastquestion.screens.OptionsScreen;

public class UIButtonListeners {
	static class GalaxyMapButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("GalaxyMapButtonListener click");
        	ScreenManager screenManager = UISidebar.getScreenManager();
        	DefaultScreen oldScreen = (DefaultScreen)screenManager.getScreen();
        	if(!(oldScreen instanceof UniverseRenderer)){
        		if(screenManager.isDisposableScreen(oldScreen))
        			oldScreen.dispose();
       				DefaultScreen newScreen = screenManager.getScreenType(UniverseRenderer.class);
       				screenManager.setScreen(newScreen);
       				newScreen.setInputProcessor(screenManager.getInputProcessorForScreen(newScreen));
        	}
        }
	}

	static class SystemViewButtonListener extends ClickListener {
        @Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("SystemViewButtonListener click");
        }
	}

	static class ResearchButtonListener extends ClickListener {
        @Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("ResearchButtonListener click");
        }
	}

	static class IntelligenceButtonListener extends ClickListener {
        @Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("IntelligenceButtonListener click");
        }
	}

	static class DiplomacyButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("DiplomacyButtonListener click");
        }
	}

	static class TradeButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("TradeButtonListener click");
        }
	}

	static class EmpireOverviewButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("EmpireOverviewButtonListener click");
        }
	}

	static class OptionsButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("OptionsButtonListener click");
        	ScreenManager screenManager = UISidebar.getScreenManager();
        	DefaultScreen oldScreen = (DefaultScreen)screenManager.getScreen();
        	if(!(oldScreen instanceof OptionsScreen)){
        		if(screenManager.isDisposableScreen(oldScreen))
        			oldScreen.dispose();
        		DefaultScreen newScreen = screenManager.getScreenType(OptionsScreen.class);
        		if(newScreen == null) {
        			newScreen = new OptionsScreen(screenManager);
        			screenManager.addScreen(newScreen);
        			screenManager.saveInputProcessor(newScreen, newScreen.getInputProcessor());
        		}
        		screenManager.setScreen(newScreen);
        		newScreen.setInputProcessor(screenManager.getInputProcessorForScreen(newScreen));
        	}
        }
	}

	static class EndTurnButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("EndTurnButtonListener click");
        	ScreenManager screenManager = UISidebar.getScreenManager();
        	screenManager.getUniverseMap().processTurn();
        }
	}
}