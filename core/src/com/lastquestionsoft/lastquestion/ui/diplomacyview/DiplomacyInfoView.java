package com.lastquestionsoft.lastquestion.ui.diplomacyview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.utils.ArrayMap;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Minor;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.ui.screens.DiplomacyScreen;
import com.lastquestionsoft.lastquestion.utils.Pair;

public class DiplomacyInfoView {
    private Skin skin;
    private Stage stage;
    private ScreenManager manager;
    private Major playerRace;
    private Color normalColor;
    private Color markColor;
    private Table nameTable;
    private ScrollPane descPane;
    private Table descTable;
    private Table infoTable;

    public DiplomacyInfoView(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        this.manager = manager;
        this.stage = stage;
        this.skin = skin;
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(200, 800, 800, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
        nameTable.add(StringDB.getString("DIPLOMACY_MENUE_INFO"), "hugeFont", normalColor);
        nameTable.setVisible(false);

        descTable = new Table();
        descTable.align(Align.topLeft);
        descTable.setSkin(skin);

        descPane = new ScrollPane(descTable);
        rect = GameConstants.coordsToRelative(212, 230, 941, 155);
        descPane.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        descPane.setScrollingDisabled(true, false);
        stage.addActor(descPane);
        descPane.setVisible(false);

        infoTable = new Table();
        rect = GameConstants.coordsToRelative(240, 530, 305, 230);
        infoTable.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        infoTable.align(Align.top);
        infoTable.setSkin(skin);
        stage.addActor(infoTable);
        infoTable.setVisible(false);

        //TODO: cancel button y = 280, height = 25
    }
    public void show() {
        nameTable.setVisible(true);
        Race currentRace = ((DiplomacyScreen)manager.getScreen()).getSelectedRace();
        if(currentRace != null) {
            descTable.clear();
            descPane.setVisible(true);
            Label descLabel = new Label(currentRace.getDescription(), skin, "mediumFont", normalColor);
            descLabel.setWrap(true);
            descTable.add(descLabel).width(descPane.getWidth());

            infoTable.clear();
            infoTable.setVisible(true);
            infoTable.row();
            addInfo(StringDB.getString("NAME").toUpperCase() + ":", currentRace.getName());
            String text = currentRace.getHomeSystemName();
            if(!text.equals("")) {
                String add = String.format(" (%s)", StringDB.getString("UNKNOWN"));
                for(int i = 0; i < manager.getUniverseMap().getStarSystems().size; i++) {
                    StarSystem ss = manager.getUniverseMap().getStarSystems().get(i);
                    if(ss.getName().equals(text) && ss.getKnown(playerRace.getRaceId())) {
                        add = String.format(" (%s)", ss.getCoordinates().toString());
                        break;
                    }
                }
                text += add;
            }
            addInfo(StringDB.getString("HOMESYSTEM").toUpperCase() + ":", text);
            Pair<String, Color> diplomacyStatus = printDiplomacyStatus(playerRace, currentRace);
            addInfo(StringDB.getString("RELATIONSHIP").toUpperCase() + ":", diplomacyStatus.getFirst(), markColor, diplomacyStatus.getSecond());
            String s1 = "";
            text = "";
            Color color1 = new Color(markColor);
            Color color2 = new Color(normalColor);
            if(currentRace.isMinor()) {
                s1 = StringDB.getString("ACCEPTANCE").toUpperCase() + ":";
                text = String.format("%d%%", (int)(((Minor)currentRace).getAcceptancePoints(playerRace.getRaceId())/50));
            } else if(currentRace.isMajor() && playerRace.getDefencePact(currentRace.getRaceId())) {
                if(playerRace.getDefencePactDuration(currentRace.getRaceId()) != 0)
                    s1 = String.format("%s (%d)", StringDB.getString("DEFENCE_PACT"), playerRace.getDefencePactDuration(currentRace.getRaceId()));
                else
                    s1 = StringDB.getString("DEFENCE_PACT");
                color1 = new Color(226/255.0f, 44/255.0f, 250/255.0f, 1.0f);
                color2 = new Color(226/255.0f, 44/255.0f, 250/255.0f, 1.0f);
            }
            addInfo(s1, text, color1, color2);
            s1 = StringDB.getString("KNOWN_EMPIRES").toUpperCase() + ":";
            addInfo(s1, "");
            if(playerRace.getAgreement(currentRace.getRaceId()).getType() >= DiplomaticAgreement.FRIENDSHIP.getType()) {
                ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
                for(int i = 0; i < majors.size; i++) {
                    Major major = majors.getValueAt(i);
                    String majorId = majors.getKeyAt(i);
                    if(!majorId.equals(currentRace.getRaceId()) && !majorId.equals(playerRace.getRaceId()))
                        if(currentRace.isRaceContacted(majorId)) {
                            s1 = major.getName();
                            Pair<String, Color> status = printDiplomacyStatus(major, currentRace);
                            addInfo(s1, status.getFirst(), normalColor, status.getSecond());
                        }
                }
            } else {
                s1 = StringDB.getString("NO_SPECS");
                addInfo(s1, "", normalColor, normalColor);
            }
        }
    }
    private Pair<String, Color> printDiplomacyStatus(Race ourRace, Race theirRace) {
        String raceId = theirRace.getRaceId();
        String text = "";
        Color color = new Color(normalColor);
        if(!ourRace.isMajor())
            return new Pair<String, Color>(text, color);
        Major majorRace = (Major)ourRace;
        if(theirRace.isMinor() && ((Minor)theirRace).isSubjugated()) {
            text = StringDB.getString("SUBJUGATED", false, theirRace.getOwner().getName());
            color = new Color(178/255.0f, 0, 1.0f, 1.0f);
            return new Pair<String, Color>(text, color);
        }

        switch(majorRace.getAgreement(raceId)) {
            case NONE:
                text = StringDB.getString("NONE");
                break;
            case NAP:
                if(theirRace.isMajor() && majorRace.getAgreementDuration(raceId) != 0)
                    text = String.format("%s (%d)", StringDB.getString("NON_AGGRESSION_SHORT"), majorRace.getAgreementDuration(raceId));
                else
                    text = StringDB.getString("NON_AGGRESSION_SHORT");
                color = new Color(139/255.0f, 175/255.0f, 172/255.0f, 1.0f);
                break;
            case TRADE:
                if(theirRace.isMajor() && majorRace.getAgreementDuration(raceId) != 0)
                    text = String.format("%s (%d)", StringDB.getString("TRADE_AGREEMENT_SHORT"), majorRace.getAgreementDuration(raceId));
                else
                    text = StringDB.getString("TRADE_AGREEMENT_SHORT");
                color = new Color(233/255.0f, 183/255.0f, 12/255.0f, 1.0f);
                break;
            case FRIENDSHIP:
                if(theirRace.isMajor() && majorRace.getAgreementDuration(raceId) != 0)
                    text = String.format("%s (%d)", StringDB.getString("FRIENDSHIP_SHORT"), majorRace.getAgreementDuration(raceId));
                else
                    text = StringDB.getString("FRIENDSHIP_SHORT");
                color = new Color(6/255.0f, 187/255.0f, 34/255.0f, 1.0f);
                break;
            case COOPERATION:
                if(theirRace.isMajor() && majorRace.getAgreementDuration(raceId) != 0)
                    text = String.format("%s (%d)", StringDB.getString("COOPERATION"), majorRace.getAgreementDuration(raceId));
                else
                    text = StringDB.getString("COOPERATION");
                color = new Color(37/255.0f, 159/255.0f, 250/255.0f, 1.0f);
                break;
            case ALLIANCE:
                if(theirRace.isMajor() && majorRace.getAgreementDuration(raceId) != 0)
                    text = String.format("%s (%d)", StringDB.getString("ALLIANCE"), majorRace.getAgreementDuration(raceId));
                else
                    text = StringDB.getString("ALLIANCE");
                color = new Color(29/255.0f, 29/255.0f, 248/255.0f, 1.0f);
                break;
            case MEMBERSHIP:
                text = StringDB.getString("MEMBERSHIP");
                color = new Color(115/255.0f, 12/255.0f, 228/255.0f, 1.0f);
                break;
            case WAR:
                text = StringDB.getString("WAR");
                color = new Color(220/255.0f, 15/255.0f, 15/255.0f, 1.0f);
                break;
        }

        return new Pair<String, Color>(text, color);
    }
    private void addInfo(String s1, String s2) {
        addInfo(s1, s2, markColor, normalColor);
    }
    private void addInfo(String s1, String s2, Color color1, Color color2) {
        if(infoTable.getCells().size != 0)
            infoTable.row();
        Button.ButtonStyle bs  = new Button.ButtonStyle();
        Button button = new Button(bs);
        button.setSkin(skin);
        BitmapFont font = skin.getFont("mediumFont");
        float textWidth = font.getBounds(s1).width;
        button.add(s1, "mediumFont", color1).align(Align.left);
        float sp = infoTable.getWidth() - textWidth - font.getBounds(s2).width;
        button.add(s2, "mediumFont", color2).spaceLeft(sp).align(Align.right);
        if(s1.equals("") && s2.equals("") && infoTable.getCells().size != 0) {
            stage.draw(); //validate so that we can calulate height
            infoTable.add(button).height(infoTable.getCells().get(0).getActorHeight());
        } else
            infoTable.add(button);
    }
    public void hide() {
        nameTable.setVisible(false);
        descPane.setVisible(false);
        infoTable.setVisible(false);
    }
}
