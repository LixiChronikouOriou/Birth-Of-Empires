package com.lastquestionsoft.lastquestion.ui;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.galaxy.UniverseRenderer;
import com.lastquestionsoft.lastquestion.ui.screens.IntelScreen;
import com.lastquestionsoft.lastquestion.ui.screens.OptionsScreen;
import com.lastquestionsoft.lastquestion.ui.screens.ResearchScreen;
import com.lastquestionsoft.lastquestion.ui.screens.SystemBuildScreen;

public class UIButtonListeners {
	static class GalaxyMapButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("GalaxyMapButtonListener click");
        	ScreenManager screenManager = UISidebar.getScreenManager();
        	DefaultScreen oldScreen = (DefaultScreen)screenManager.getScreen();
        	if(!(oldScreen instanceof UniverseRenderer)){
        		if(screenManager.isDisposableScreen(oldScreen)) {
        			screenManager.removeScreen(oldScreen);
        			oldScreen.dispose();
        		}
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
        	ScreenManager screenManager = UISidebar.getScreenManager();
        	DefaultScreen oldScreen = (DefaultScreen)screenManager.getScreen();
        	if(!(oldScreen instanceof SystemBuildScreen)){
        		if(screenManager.isDisposableScreen(oldScreen)) {
        			screenManager.removeScreen(oldScreen);
        			oldScreen.dispose();
        		}
        		DefaultScreen newScreen = screenManager.getScreenType(SystemBuildScreen.class);
        		if(newScreen == null) {
        			newScreen = new SystemBuildScreen(screenManager);
        			screenManager.addScreen(newScreen, false);
        			screenManager.saveInputProcessor(newScreen, newScreen.getInputProcessor());
        		}
        		screenManager.setScreen(newScreen);
        		newScreen.setInputProcessor(screenManager.getInputProcessorForScreen(newScreen));
        	}
        }
	}

	static class ResearchButtonListener extends ClickListener {
        @Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("ResearchButtonListener click");
        	ScreenManager screenManager = UISidebar.getScreenManager();
        	DefaultScreen oldScreen = (DefaultScreen)screenManager.getScreen();
        	if(!(oldScreen instanceof ResearchScreen)){
        		if(screenManager.isDisposableScreen(oldScreen)) {
        			screenManager.removeScreen(oldScreen);
        			oldScreen.dispose();
        		}
        		DefaultScreen newScreen = screenManager.getScreenType(ResearchScreen.class);
        		if(newScreen == null) {
        			newScreen = new ResearchScreen(screenManager);
        			screenManager.addScreen(newScreen, false);
        			screenManager.saveInputProcessor(newScreen, newScreen.getInputProcessor());
        		}
        		screenManager.setScreen(newScreen);
        		newScreen.setInputProcessor(screenManager.getInputProcessorForScreen(newScreen));
        	}
        }
	}

	static class IntelligenceButtonListener extends ClickListener {
        @Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("IntelligenceButtonListener click");
        	ScreenManager screenManager = UISidebar.getScreenManager();
        	DefaultScreen oldScreen = (DefaultScreen)screenManager.getScreen();
        	if(!(oldScreen instanceof IntelScreen)){
        		if(screenManager.isDisposableScreen(oldScreen)) {
        			screenManager.removeScreen(oldScreen);
        			oldScreen.dispose();
        		}
        		DefaultScreen newScreen = screenManager.getScreenType(IntelScreen.class);
        		if(newScreen == null) {
        			newScreen = new IntelScreen(screenManager);
        			screenManager.addScreen(newScreen, false);
        			screenManager.saveInputProcessor(newScreen, newScreen.getInputProcessor());
        		}
        		screenManager.setScreen(newScreen);
        		newScreen.setInputProcessor(screenManager.getInputProcessorForScreen(newScreen));
        	}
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
        		if(screenManager.isDisposableScreen(oldScreen)) {
        			screenManager.removeScreen(oldScreen);
        			oldScreen.dispose();
        		}
        		DefaultScreen newScreen = screenManager.getScreenType(OptionsScreen.class);
        		if(newScreen == null) {
        			newScreen = new OptionsScreen(screenManager);
        			screenManager.addScreen(newScreen, true);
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