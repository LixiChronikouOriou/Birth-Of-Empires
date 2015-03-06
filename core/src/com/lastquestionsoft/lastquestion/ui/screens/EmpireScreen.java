package com.lastquestionsoft.lastquestion.ui.screens;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.ui.empireview.EmpireDemographicsView;
import com.lastquestionsoft.lastquestion.ui.empireview.EmpireNewsFilterButtonType;
import com.lastquestionsoft.lastquestion.ui.empireview.EmpireNewsList;
import com.lastquestionsoft.lastquestion.ui.empireview.EmpireShipOverview;
import com.lastquestionsoft.lastquestion.ui.empireview.EmpireSystemOverview;
import com.lastquestionsoft.lastquestion.ui.empireview.EmpireTopView;
import com.lastquestionsoft.lastquestion.ui.empireview.EmpireVictoryView;
import com.lastquestionsoft.lastquestion.ui.empireview.EmpireViewMainButtonType;

public class EmpireScreen extends ZoomableScreen {
	private EmpireViewMainButtonType selectedButton;
	private TextButton[] buttons;
	private int numButtons = EmpireViewMainButtonType.values().length;
	private EmpireNewsList evList;
	private EmpireSystemOverview evSystems;
	private EmpireShipOverview evShips;
	private EmpireDemographicsView evDemographics;
	private EmpireTopView evTop5;
	private EmpireVictoryView evVictory;
	//double click go to event, long press delete event

	public EmpireScreen(final ScreenManager manager) {
		super(manager, "newsovmenu","");

		evList = new EmpireNewsList(manager, mainStage, skin, sidebarLeft.getPosition());
		evSystems = new EmpireSystemOverview(manager, mainStage, skin, sidebarLeft.getPosition());
		evShips = new EmpireShipOverview(manager, mainStage, skin, sidebarLeft.getPosition());
		evDemographics = new EmpireDemographicsView(manager, mainStage, skin, sidebarLeft.getPosition());
		evTop5 = new EmpireTopView(manager, mainStage, skin, sidebarLeft.getPosition());
		evVictory = new EmpireVictoryView(manager, mainStage, skin, sidebarLeft.getPosition());

		buttons = new TextButton[numButtons];
		TextButtonStyle style = skin.get("default", TextButtonStyle.class);
		float xOffset = sidebarLeft.getPosition().getWidth();
		selectedButton = EmpireViewMainButtonType.EVENTS_BUTTON;
		for(int i = 0; i < numButtons; i++) {
            buttons[i] = new TextButton(StringDB.getString(EmpireViewMainButtonType.values()[i].getLabel()), style);
    		Rectangle rect = GameConstants.coordsToRelative(25 + i * 190, 60, 180, 35);
			buttons[i].setBounds((int)(rect.x + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
			buttons[i].setUserObject(EmpireViewMainButtonType.values()[i]);

			if(!needEnabled(EmpireViewMainButtonType.values()[i])) {
				buttons[i].setDisabled(true);
				skin.setEnabled(buttons[i], false);
			}

			buttons[i].addListener(new ClickListener() {
				@Override
		        public void clicked(InputEvent event, float x, float y){
					TextButton button = (TextButton)event.getListenerActor();
					if(!button.isDisabled()) {
						EmpireViewMainButtonType selected = (EmpireViewMainButtonType)event.getListenerActor().getUserObject();
						setToSelection(selected);
					}
				}
			});
			mainStage.addActor(buttons[i]);
		}
	}
	@Override
	public void show() {
		super.show();
		setBackground(selectedButton.getBgImage());
		if(selectedButton.equals(EmpireViewMainButtonType.EVENTS_BUTTON)) {
			evList.setToSelection(EmpireNewsFilterButtonType.BUTTON_ALL);
			evList.show();
		} else if(selectedButton.equals(EmpireViewMainButtonType.SYSTEMS_BUTTON)) {
			evSystems.show();
		} else if(selectedButton.equals(EmpireViewMainButtonType.SHIPS_BUTTON)) {
			evShips.show();
		} else if(selectedButton.equals(EmpireViewMainButtonType.STATUS_BUTTON)) {
			evDemographics.show();
		} else if(selectedButton.equals(EmpireViewMainButtonType.TOP_BUTTON)) {
			evTop5.show();
		} else if(selectedButton.equals(EmpireViewMainButtonType.VICTORIES_BUTTON)) {
			evVictory.show();
		}
	}
	@Override
	public void hide() {
		evList.hide();
		evSystems.hide();
		evShips.hide();
		evDemographics.hide();
		evTop5.hide();
		evVictory.hide();
	}
	private boolean needEnabled(EmpireViewMainButtonType type) {
		if(type == selectedButton)
			return false;
		return true;
	}
	public void setToSelection(EmpireViewMainButtonType selected) {
		selectedButton = selected;
		for(int i = 0; i < numButtons; i++)
			if(!needEnabled(EmpireViewMainButtonType.values()[i])) {
				buttons[i].setDisabled(true);
				skin.setEnabled(buttons[i], false);
			} else {
				buttons[i].setDisabled(false);
				skin.setEnabled(buttons[i], true);
			}
		hide(); //redraw...
		show();
	}
    @SuppressWarnings("unused")
	public void setSubMenu(int id) {
		setToSelection(EmpireViewMainButtonType.fromInt(id));
	}
}
