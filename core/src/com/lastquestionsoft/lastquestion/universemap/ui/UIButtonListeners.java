package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.LastQuestion;
import com.lastquestionsoft.lastquestion.screens.OptionsScreen;
import com.lastquestionsoft.lastquestion.universemap.UniverseRenderer;

public class UIButtonListeners {
	static class GalaxyMapButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("Galaxy button click");
        	Game game = UISidebar.getGame();
        	Screen oldScreen = game.getScreen();
        	if(!(oldScreen instanceof UniverseRenderer)){
        		if(((LastQuestion)game).isDisposableScreen(oldScreen))
        			oldScreen.dispose();
        		for(Screen newScreen : ((LastQuestion)game).getNonDisposableScreens()) {
        			if(newScreen instanceof UniverseRenderer) {
        				game.setScreen(newScreen);
        				((UniverseRenderer) newScreen).setInputProcessor(
        						(((LastQuestion)game).getInputProcessorForScreen(newScreen)));
        			}
        		}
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
        	Game game = UISidebar.getGame();
        	Screen oldScreen = game.getScreen();
        	if(!(oldScreen instanceof OptionsScreen)){
        		if(((LastQuestion)game).isDisposableScreen(oldScreen))
        			oldScreen.dispose();
        		game.setScreen(new OptionsScreen(game));
        	}
        }
	}

	static class EndTurnButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("EndTurnButtonListener click");
        }
	}
}