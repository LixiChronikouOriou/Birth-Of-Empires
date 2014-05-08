package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class UIButtonListeners {
	static class GalaxyMapButtonListener extends ClickListener {
        @Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("Galaxy button click");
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
        }
	}

	static class EndTurnButtonListener extends ClickListener {
		@Override
        public void clicked(InputEvent event, float x, float y){
        	System.out.println("EndTurnButtonListener click");
        }
	}
}
