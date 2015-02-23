package com.lastquestionsoft.lastquestion.ui.diplomacyview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.DiplomacyInfoType;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.DiplomacyInfo;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ui.screens.DiplomacyScreen;
import com.lastquestionsoft.lastquestion.utils.ScrollEvent;
import com.lastquestionsoft.lastquestion.utils.VerticalScroller;

public class DiplomacyInView implements ScrollEvent {
    private ScreenManager manager;
    private Stage stage;
    private Skin skin;
    private Major playerRace;
    private Table nameTable;
    private VerticalScroller infoListPane;
    private VerticalGroup infoListTable;
    private Color normalColor;
    private Color markColor;
    private Color oldColor;
    private Button infoSelection = null;
    private Texture selectTexture;
    private DiplomacyInfo clickedInfo;
    private Array<Button> infoItems;

    public DiplomacyInView(final ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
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
        nameTable.add(StringDB.getString("DIPLOMACY_MENUE_RECEIPTS"), "hugeFont", normalColor);
        nameTable.setVisible(false);

        infoListTable = new VerticalGroup();
        infoListTable.align(Align.topLeft);

        infoListPane = new VerticalScroller(infoListTable);
        infoListPane.setEventHandler(this);
        rect = GameConstants.coordsToRelative(190, 535, 148, 450);
        infoListPane.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        infoListPane.setScrollingDisabled(true, false);
        stage.addActor(infoListPane);
        infoListPane.setVisible(false);

        selectTexture = manager.getAssetManager().get("graphics/ui/listselect.png");
        infoItems = new Array<Button>();
    }
    public void show() {
        nameTable.setVisible(true);
        infoListTable.clear();
        infoItems.clear();
        int pad = (int)GameConstants.wToRelative(7);
        Array<DiplomacyInfo> incomingInfos = playerRace.getIncomingDiplomacyNews();
        for(int i = 0; i < incomingInfos.size; i++) {
            DiplomacyInfo info = incomingInfos.get(i);
            Button.ButtonStyle bs = new Button.ButtonStyle();
            Button button = new Button(bs);
            button.align(Align.left);
            Label rlabel;
            String text = "";
            if(info.flag == DiplomacyInfoType.DIPLOMACY_OFFER.getType()) {
                if(info.type == DiplomaticAgreement.PRESENT)
                    text = StringDB.getString("PRESENT");
                else if(info.type == DiplomaticAgreement.REQUEST)
                    text = StringDB.getString("REQUEST");
                else if(info.type == DiplomaticAgreement.WAR)
                    text = StringDB.getString("WAR");
                else
                    text = StringDB.getString("SUGGESTION");
            } else if(info.flag == DiplomacyInfoType.DIPLOMACY_ANSWER.getType())
                text = StringDB.getString("ANSWER");
            rlabel = new Label(text, skin, "normalFont", Color.WHITE);
            rlabel.setColor(normalColor);
            rlabel.setUserObject(incomingInfos.get(i));
            button.setUserObject(rlabel);
            button.add().width(pad);
            button.add(rlabel).width((int) (infoListPane.getWidth() - pad * 2));
            button.add().width(pad);
            button.addListener(new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    Button b = (Button)event.getListenerActor();
                    markDiploListSelected(b);
                    clickedInfo = getDiploInfo(b);
                    ((DiplomacyScreen)manager.getScreen()).getRaceList().setDiploInfo(clickedInfo);
                    manager.getScreen().show();
                }
            });
            infoListTable.addActor(button);
            infoItems.add(button);
        }
        infoListPane.setVisible(true);

        stage.draw();
        clickedInfo = ((DiplomacyScreen)manager.getScreen()).getRaceList().getSelectedDiploInfo();
        Button btn = null;

        if(clickedInfo != null) {
            for(Button b : infoItems) {
                DiplomacyInfo info = getDiploInfo(b);
                if(info.type == clickedInfo.type && info.flag == clickedInfo.flag && info.fromRace.equals(clickedInfo.fromRace) && info.toRace.equals(clickedInfo.toRace)) {
                    btn = b;
                    break;
                }
            }
            ((DiplomacyScreen)manager.getScreen()).getBottomView().show(clickedInfo.headLine, clickedInfo.text);
        } else {
            ((DiplomacyScreen)manager.getScreen()).getBottomView().show();
        }

        if(btn != null)
            markDiploListSelected(btn);
        //TODO: buttons to accept/decline, transfer resources etc.
    }
    public void hide(){
        nameTable.setVisible(false);
        infoListPane.setVisible(false);
    }
    @Override
    public void scrollEventY(float pixelsY) {
        ((DiplomacyScreen)manager.getScreen()).getRaceList().setScrollY(pixelsY);
    }
    public void setScrollY(float pixelsY) {
        infoListPane.setScrollY(pixelsY);
    }
    private void markDiploListSelected(Button b) {
        if(infoSelection != null) {
            infoSelection.getStyle().up = null;
            infoSelection.getStyle().down = null;
            ((Label)infoSelection.getUserObject()).setColor(oldColor);
        }
        if(b == null)
            b = infoSelection;
        Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        oldColor = new Color(((Label)b.getUserObject()).getColor());
        ((Label)b.getUserObject()).setColor(markColor);
        infoSelection = b;
    }
    private DiplomacyInfo getDiploInfo(Button b) {
        return ((DiplomacyInfo)((Label) b.getUserObject()).getUserObject());
    }
}
