package com.lastquestionsoft.lastquestion.ui.diplomacyview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ArrayMap;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.DiplomacyInfoType;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.DiplomacyInfo;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Minor;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.ui.screens.DiplomacyScreen;

public class DiplomacyOutView {
    private ScreenManager manager;
    private Skin skin;
    private Major playerRace;
    private Color normalColor;
    private Table nameTable;
    private Table chooseText;
    private Table offerTypeButtons;
    private TextButton sendButton;
    private DiplomacyInfo outGoingInfo;
    private boolean showSendButton;

    public DiplomacyOutView(final ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        this.manager = manager;
        this.skin = skin;
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;

        outGoingInfo = new DiplomacyInfo();

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(200, 800, 800, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
        nameTable.add(StringDB.getString("DIPLOMACY_MENUE_OFFERS"), "hugeFont", normalColor);
        nameTable.setVisible(false);

        chooseText = new Table();
        rect = GameConstants.coordsToRelative(260, 540, 320, 25);
        chooseText.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        chooseText.align(Align.center);
        chooseText.setSkin(skin);
        stage.addActor(chooseText);
        chooseText.add(StringDB.getString("CHOOSE_OFFER")+":", "normalFont", normalColor);
        chooseText.setVisible(false);

        offerTypeButtons = new Table();
        rect = GameConstants.coordsToRelative(235, 500, 372, 200);
        offerTypeButtons.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        offerTypeButtons.align(Align.center);
        offerTypeButtons.setSkin(skin);
        stage.addActor(offerTypeButtons);
        offerTypeButtons.setVisible(false);

        TextButton.TextButtonStyle style = skin.get("default", TextButton.TextButtonStyle.class);
        sendButton = new TextButton(StringDB.getString("BTN_SEND"), style);
        rect = GameConstants.coordsToRelative(975, 50, 180, 35);
        sendButton.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        stage.addActor(sendButton);
        sendButton.setVisible(false);
        sendButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                TextButton button = (TextButton)event.getListenerActor();
                String label = StringDB.getString("BTN_SEND");
                if(button.getText().toString().equals(label)) {
                    outGoingInfo.flag = DiplomacyInfoType.DIPLOMACY_OFFER.getType();
                    outGoingInfo.sendRound = manager.getCurrentRound();
                    playerRace.getOutgoingDiplomacyNews().add(outGoingInfo);
                    //TODO: takeorGetBackResLat(true);
                } else {
                    for(int i = 0; i < playerRace.getOutgoingDiplomacyNews().size; i++) {
                        DiplomacyInfo di = playerRace.getOutgoingDiplomacyNews().get(i);
                        Race race = ((DiplomacyScreen)manager.getScreen()).getSelectedRace();
                        if(di.flag == DiplomacyInfoType.DIPLOMACY_OFFER.getType() && di.toRace.equals(race.getRaceId()) && di.fromRace.equals(playerRace.getRaceId())) {
                            playerRace.getOutgoingDiplomacyNews().removeIndex(i);
                            break;
                        }
                    }
                }
                show();
            }
        });
        showSendButton = true;
    }
    public void show() {
        nameTable.setVisible(true);
        chooseText.setVisible(true);
        drawOfferMainButtons();
    }
    public void hide() {
        nameTable.setVisible(false);
        chooseText.setVisible(false);
        offerTypeButtons.setVisible(false);
        sendButton.setVisible(false);
    }
    private void drawOfferMainButtons() {
        offerTypeButtons.clear();
        Race race = ((DiplomacyScreen)manager.getScreen()).getSelectedRace();
        if(race != null) {
            showSendButton = !playerRace.isOfferPending(race.getRaceId());

            TextButton.TextButtonStyle style = skin.get("default", TextButton.TextButtonStyle.class);
            float hpad = GameConstants.wToRelative(10);
            float buttonWidth = offerTypeButtons.getWidth()/2 - hpad;
            float vpad = GameConstants.hToRelative(5);
            float buttonHeight = offerTypeButtons.getHeight()/5 - vpad;
            ClickListener listener = new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    TextButton button = (TextButton)event.getListenerActor();
                    if(!button.isDisabled()) {
                        System.out.println("selected " + button.getText());
                        Race race = ((DiplomacyScreen)manager.getScreen()).getSelectedRace();
                        outGoingInfo.reset();
                        //TODO: outGoingInfo.coord
                        outGoingInfo.type = (DiplomaticAgreement)button.getUserObject();
                        outGoingInfo.fromRace = playerRace.getRaceId();
                        outGoingInfo.toRace = race.getRaceId();
                        show();
                    }
                }
            };
            TextButton button = new TextButton(StringDB.getString("BTN_TRADECONTRACT"), style);
            button.setUserObject(DiplomaticAgreement.TRADE);
            button.addListener(listener);
            disableIfNeeded(button, DiplomaticAgreement.TRADE);
            offerTypeButtons.add(button).width((int) buttonWidth).height((int) buttonHeight).spaceBottom((int) vpad).spaceRight((int) hpad);
            button = new TextButton(StringDB.getString("BTN_FRIENDSHIP"), style);
            button.setUserObject(DiplomaticAgreement.FRIENDSHIP);
            button.addListener(listener);
            disableIfNeeded(button, DiplomaticAgreement.FRIENDSHIP);
            offerTypeButtons.add(button).width((int) buttonWidth).height((int) buttonHeight).spaceBottom((int) vpad);
            offerTypeButtons.row();
            button = new TextButton(StringDB.getString("BTN_COOPERATION"), style);
            button.setUserObject(DiplomaticAgreement.COOPERATION);
            button.addListener(listener);
            disableIfNeeded(button, DiplomaticAgreement.COOPERATION);
            offerTypeButtons.add(button).width((int)buttonWidth).height((int)buttonHeight).spaceBottom((int)vpad).spaceRight((int) hpad);
            button = new TextButton(StringDB.getString("BTN_ALLIANCE"), style);
            button.setUserObject(DiplomaticAgreement.ALLIANCE);
            button.addListener(listener);
            disableIfNeeded(button, DiplomaticAgreement.ALLIANCE);
            offerTypeButtons.add(button).width((int) buttonWidth).height((int) buttonHeight).spaceBottom((int) vpad);
            offerTypeButtons.row();
            if (race.isMajor()) {
                button = new TextButton(StringDB.getString("BTN_NAP"), style);
                button.setUserObject(DiplomaticAgreement.NAP);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.NAP);
                offerTypeButtons.add(button).width((int)buttonWidth).height((int)buttonHeight).spaceBottom((int)vpad).spaceRight((int) hpad);
                button = new TextButton(StringDB.getString("BTN_DEFENCE"), style);
                button.setUserObject(DiplomaticAgreement.DEFENCEPACT);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.DEFENCEPACT);
                offerTypeButtons.add(button).width((int) buttonWidth).height((int) buttonHeight).spaceBottom((int) vpad);
                offerTypeButtons.row();
                button = new TextButton(StringDB.getString("BTN_PRESENT"), style);
                button.setUserObject(DiplomaticAgreement.PRESENT);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.PRESENT);
                offerTypeButtons.add(button).width((int)buttonWidth).height((int)buttonHeight).spaceBottom((int)vpad).spaceRight((int) hpad);
                button = new TextButton(StringDB.getString("BTN_REQUEST"), style);
                button.setUserObject(DiplomaticAgreement.REQUEST);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.REQUEST);
                offerTypeButtons.add(button).width((int) buttonWidth).height((int) buttonHeight).spaceBottom((int) vpad);
                offerTypeButtons.row();
                button = new TextButton(StringDB.getString("BTN_WAR"), style);
                button.setUserObject(DiplomaticAgreement.WAR);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.WAR);
                offerTypeButtons.add(button).width((int)buttonWidth).height((int)buttonHeight).spaceBottom((int)vpad).spaceRight((int) hpad);
                button = new TextButton(StringDB.getString("BTN_WARPACT"), style);
                button.setUserObject(DiplomaticAgreement.WARPACT);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.WARPACT);
                offerTypeButtons.add(button).width((int) buttonWidth).height((int) buttonHeight).spaceBottom((int) vpad);
            } else {
                button = new TextButton(StringDB.getString("BTN_MEMBERSHIP"), style);
                button.setUserObject(DiplomaticAgreement.MEMBERSHIP);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.MEMBERSHIP);
                offerTypeButtons.add(button).width((int)buttonWidth).height((int)buttonHeight).spaceBottom((int)vpad).spaceRight((int) hpad);
                button = new TextButton(StringDB.getString("BTN_WAR"), style);
                button.setUserObject(DiplomaticAgreement.WAR);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.WAR);
                offerTypeButtons.add(button).width((int) buttonWidth).height((int) buttonHeight).spaceBottom((int) vpad);
                offerTypeButtons.row();
                button = new TextButton(StringDB.getString("BTN_PRESENT"), style);
                button.setUserObject(DiplomaticAgreement.PRESENT);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.PRESENT);
                offerTypeButtons.add(button).width((int)buttonWidth).height((int)buttonHeight).spaceBottom((int)vpad).spaceRight((int) hpad);
                button = new TextButton(StringDB.getString("BTN_CORRUPTION"), style);
                button.setUserObject(DiplomaticAgreement.CORRUPTION);
                button.addListener(listener);
                disableIfNeeded(button, DiplomaticAgreement.CORRUPTION);
                offerTypeButtons.add(button).width((int) buttonWidth).height((int) buttonHeight).spaceBottom((int) vpad);
            }
            offerTypeButtons.setVisible(true);

            String sendStr = "";
            if(!showSendButton) {
                sendStr = StringDB.getString("BTN_CANCEL");
            } else {
                    if (outGoingInfo.type != DiplomaticAgreement.NONE && outGoingInfo.type != DiplomaticAgreement.PRESENT && outGoingInfo.type != DiplomaticAgreement.CORRUPTION && outGoingInfo.type != DiplomaticAgreement.REQUEST && outGoingInfo.type != DiplomaticAgreement.WARPACT)
                        sendStr = StringDB.getString("BTN_SEND");
                    else if(outGoingInfo.type == DiplomaticAgreement.PRESENT || outGoingInfo.type == DiplomaticAgreement.CORRUPTION || outGoingInfo.type == DiplomaticAgreement.REQUEST) {
                        if (outGoingInfo.credits > 0
                                || outGoingInfo.resources[ResourceTypes.TITAN.getType()] > 0
                                || outGoingInfo.resources[ResourceTypes.DEUTERIUM.getType()] > 0
                                || outGoingInfo.resources[ResourceTypes.DURANIUM.getType()] > 0
                                || outGoingInfo.resources[ResourceTypes.CRYSTAL.getType()] > 0
                                || outGoingInfo.resources[ResourceTypes.IRIDIUM.getType()] > 0
                                || outGoingInfo.resources[ResourceTypes.DERITIUM.getType()] > 0)
                            sendStr = StringDB.getString("BTN_SEND");
                    } else if(outGoingInfo.type == DiplomaticAgreement.WARPACT)
                        if(!outGoingInfo.warpactEnemy.equals(""))
                            sendStr = StringDB.getString("BTN_SEND");
            }
            if(!sendStr.equals("")) {
                sendButton.setText(sendStr);
                sendButton.setVisible(true);
            } else
                sendButton.setVisible(false);
        }
    }
    private void disableIfNeeded(TextButton button, DiplomaticAgreement agreement) {
        if(agreement == outGoingInfo.type) {
            disableButton(button);
            return;
        }
        Race race = ((DiplomacyScreen)manager.getScreen()).getSelectedRace();
        if(!showSendButton)
            disableButton(button);

        boolean alienDiplomacy = false;
        if(race.hasSpecialAbility(Race.RaceSpecialAbilities.SPECIAL_ALIEN_DIPLOMACY.getAbility()) || playerRace.hasSpecialAbility(Race.RaceSpecialAbilities.SPECIAL_ALIEN_DIPLOMACY.getAbility()))
            alienDiplomacy = true;

        if(race.isMajor()) {
            if (agreement == DiplomaticAgreement.TRADE)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.TRADE.getType())
                    disableButton(button);
            if (agreement == DiplomaticAgreement.FRIENDSHIP)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.FRIENDSHIP.getType())
                    disableButton(button);
            if (agreement == DiplomaticAgreement.COOPERATION)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.COOPERATION.getType())
                    disableButton(button);
            if (agreement == DiplomaticAgreement.ALLIANCE)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.ALLIANCE.getType())
                    disableButton(button);
            if (agreement == DiplomaticAgreement.NAP)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.FRIENDSHIP.getType() || playerRace.getAgreement(race.getRaceId()) == DiplomaticAgreement.NAP)
                    disableButton(button);
            if (agreement == DiplomaticAgreement.DEFENCEPACT)
                if (alienDiplomacy || playerRace.getDefencePact(race.getRaceId()) || playerRace.getAgreement(race.getRaceId()) == DiplomaticAgreement.ALLIANCE || playerRace.getAgreement(race.getRaceId()) == DiplomaticAgreement.WAR)
                    disableButton(button);
            if (agreement == DiplomaticAgreement.REQUEST)
                if (alienDiplomacy)
                    disableButton(button);
            if (agreement == DiplomaticAgreement.WARPACT)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()) == DiplomaticAgreement.WAR)
                    disableButton(button);
                else {
                    //we need to know at least 2 majors to form a warpact with one of them
                    boolean foundEnemy = false;
                    ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
                    for (int i = 0; i < majors.size; i++) {
                        String otherID = majors.getKeyAt(i);
                        if (!otherID.equals(playerRace.getRaceId()) && !otherID.equals(race.getRaceId()) && race.getAgreement(otherID) != DiplomaticAgreement.WAR && playerRace.isRaceContacted(otherID) && race.isRaceContacted(otherID)) {
                            foundEnemy = true;
                        }
                    }
                    if (!foundEnemy)
                        disableButton(button);
                }
            if (agreement == DiplomaticAgreement.WAR)
                if(playerRace.getAgreement(race.getRaceId()) == DiplomaticAgreement.WAR)
                    disableButton(button);
            if (agreement == DiplomaticAgreement.PRESENT)
                if (alienDiplomacy)
                    disableButton(button);

        } else  if(race.isMinor()) {
            //check if we can make an offer (for example if it's a member or subjugated..)
            DiplomaticAgreement status = DiplomaticAgreement.NONE;
            ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
            for(int i = 0; i < majors.size; i++) {
                String otherID = majors.getKeyAt(i);
                if(!otherID.equals(playerRace.getRaceId())) {
                    DiplomaticAgreement temp = race.getAgreement(otherID);
                    if(temp.getType() > status.getType())
                        status = temp;
                }
            }

            Minor minor = (Minor)race;
            if(minor.isSubjugated())
                disableButton(button);

            if (agreement == DiplomaticAgreement.TRADE)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.TRADE.getType() || status.getType() > DiplomaticAgreement.ALLIANCE.getType())
                    disableButton(button);
            if (agreement == DiplomaticAgreement.FRIENDSHIP)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.FRIENDSHIP.getType() || status.getType() > DiplomaticAgreement.COOPERATION.getType())
                    disableButton(button);
            if (agreement == DiplomaticAgreement.COOPERATION)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.COOPERATION.getType() || status.getType() > DiplomaticAgreement.FRIENDSHIP.getType())
                    disableButton(button);
            if (agreement == DiplomaticAgreement.ALLIANCE)
                if (alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.ALLIANCE.getType() || status.getType() > DiplomaticAgreement.FRIENDSHIP.getType())
                    disableButton(button);
            if(agreement == DiplomaticAgreement.MEMBERSHIP)
                if(alienDiplomacy || playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.MEMBERSHIP.getType() || status.getType() > DiplomaticAgreement.FRIENDSHIP.getType())
                    disableButton(button);
            if(agreement == DiplomaticAgreement.WAR)
                if(playerRace.getAgreement(race.getRaceId()) == DiplomaticAgreement.WAR || status.getType() > DiplomaticAgreement.ALLIANCE.getType())
                    disableButton(button);
            if(agreement == DiplomaticAgreement.CORRUPTION)
                if(!alienDiplomacy && (status.getType() >= DiplomaticAgreement.ALLIANCE.getType() ||(playerRace.getAgreement(race.getRaceId()).getType() >= DiplomaticAgreement.FRIENDSHIP.getType() && status.getType() >= DiplomaticAgreement.TRADE.getType())))
                {} else
                    disableButton(button);
            if(agreement == DiplomaticAgreement.PRESENT)
                if(alienDiplomacy)
                    disableButton(button);
        }
    }
    private void disableButton(TextButton button) {
        button.setDisabled(true);
        skin.setEnabled(button, false);
    }
    public void resetOutGoingInfo() {
        outGoingInfo = new DiplomacyInfo();
    }
}
