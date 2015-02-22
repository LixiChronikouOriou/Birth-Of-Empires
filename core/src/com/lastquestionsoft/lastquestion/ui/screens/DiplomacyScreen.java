package com.lastquestionsoft.lastquestion.ui.screens;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.DiplomacyInfo;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.ui.diplomacyview.DiplomacyInfoView;
import com.lastquestionsoft.lastquestion.ui.diplomacyview.DiplomacyOutView;
import com.lastquestionsoft.lastquestion.ui.diplomacyview.DiplomacyRaceList;
import com.lastquestionsoft.lastquestion.ui.diplomacyview.DiplomacyViewMainButtonType;

public class DiplomacyScreen extends ZoomableScreen {
    private DiplomacyViewMainButtonType selectedButton;
    private TextButton[] buttons;
    private int numButtons = DiplomacyViewMainButtonType.values().length;
    private DiplomacyInfoView diploInfoView;
    private DiplomacyRaceList diploRaceList;
    private DiplomacyOutView diploOutView;
    private DiplomacyInfo outGoingInfo;

    public DiplomacyScreen(final ScreenManager manager) {
		super(manager, "diploinfomenu","diplomacyV3");
        float xOffset = sidebarLeft.getPosition().getWidth();
        float yOffset = backgroundBottom.getHeight();
        outGoingInfo= new DiplomacyInfo();

        diploInfoView = new DiplomacyInfoView(manager, mainStage, sidebarLeft.getSkin(), xOffset, yOffset);
        diploRaceList = new DiplomacyRaceList(manager, mainStage, sidebarLeft.getSkin(), xOffset, yOffset);
        diploOutView = new DiplomacyOutView(manager, mainStage, sidebarLeft.getSkin(), xOffset, yOffset);

        buttons = new TextButton[numButtons];
        TextButton.TextButtonStyle style = skin.get("default", TextButton.TextButtonStyle.class);
        selectedButton = DiplomacyViewMainButtonType.INFO_BUTTON;
        for(int i = 0; i < numButtons; i++) {
            buttons[i] = new TextButton(StringDB.getString(DiplomacyViewMainButtonType.values()[i].getLabel()), style);
            Rectangle rect = GameConstants.coordsToRelative(25 + i * 220, 50, 180, 35);
            buttons[i].setBounds((int)(rect.x + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
            buttons[i].setUserObject(DiplomacyViewMainButtonType.values()[i]);

            if(!needEnabled(DiplomacyViewMainButtonType.values()[i])) {
                buttons[i].setDisabled(true);
                skin.setEnabled(buttons[i], false);
            }

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y){
                    TextButton button = (TextButton)event.getListenerActor();
                    if(!button.isDisabled()) {
                        DiplomacyViewMainButtonType selected = (DiplomacyViewMainButtonType)event.getListenerActor().getUserObject();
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
        outGoingInfo.reset();
        if(selectedButton == DiplomacyViewMainButtonType.INFO_BUTTON) {
            diploRaceList.showRaceList(null);
            diploInfoView.show();
        } else if(selectedButton == DiplomacyViewMainButtonType.OFFER_BUTTON) {
            diploRaceList.showRaceList(null);
            diploOutView.show();
        } else if(selectedButton == DiplomacyViewMainButtonType.RECEIVED_BUTTON) {
        	Major playerRace = game.getRaceController().getPlayerRace();
        	Array<Race> races = new Array<Race>();
        	for(int i = 0; i < playerRace.getIncomingDiplomacyNews().size; i++) {
        		DiplomacyInfo info =  playerRace.getIncomingDiplomacyNews().get(i);
        		races.add(game.getRaceController().getRace(info.fromRace));
        	}
        	diploRaceList.showRaceList(races);
        }
    }
	@Override
	public void hide() {
		diploInfoView.hide();
        diploRaceList.hide();
        diploOutView.hide();
	}
    private boolean needEnabled(DiplomacyViewMainButtonType type) {
        return type != selectedButton;
    }
    public void setToSelection(DiplomacyViewMainButtonType selected) {
        selectedButton = selected;
        for(int i = 0; i < numButtons; i++)
            if(!needEnabled(DiplomacyViewMainButtonType.values()[i])) {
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
        setToSelection(DiplomacyViewMainButtonType.fromInt(id));
    }
    public Race getSelectedRace() {
        return diploRaceList.getSelectedRace();
    }
    public DiplomacyInfo getOutGoingInfo() {
        return outGoingInfo;
    }
}