package com.lastquestionsoft.lastquestion.ui.shipdesignview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Research;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;

public class ShipDesignView {
	private ScreenManager manager;
	private Stage stage;
    private Skin skin;
    private Major playerRace;
    private Color normalColor;
    private Color markColor;
    private Color oldColor;
    private int selectedShipInfo;
    private Table nameTable;
    private Texture selectTexture;
    private VerticalGroup shipListScrollTable;
    private ScrollPane shipListScroller;
    private Table infoTable;
    private ScrollPane infoScroller;
    private Button shipSelection = null;
    private Array<Button> shipItems;
    private Table infoHeader;

	public ShipDesignView(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
		this.manager = manager;
		this.stage = stage;
		this.skin = skin;
		playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;

	    nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(340, 805, 400, 60);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
		nameTable.add(StringDB.getString("SHIPDESIGN"), "hugeFont", playerRace.getRaceDesign().clrNormalText);
        nameTable.setVisible(false);

		selectTexture = manager.getAssetManager().get("graphics/ui/listselect.png");

		shipListScrollTable = new VerticalGroup();
		shipListScrollTable.align(Align.top);
		shipListScroller = new ScrollPane(shipListScrollTable);
		shipListScroller.setScrollingDisabled(true, false);
		stage.addActor(shipListScroller);
		rect = GameConstants.coordsToRelative(25, 530, 194, 490);
		shipListScroller.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);

        selectedShipInfo = -1;
        shipItems = new Array<Button>();

        rect = GameConstants.coordsToRelative(270, 390, 540, 360);
        infoTable = new Table();
        infoScroller = new ScrollPane(infoTable);
        infoScroller.setScrollingDisabled(true, false);
        infoScroller.setTouchable(Touchable.childrenOnly);
        infoScroller.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        stage.addActor(infoScroller);

        infoHeader = new Table();
        rect = GameConstants.coordsToRelative(420, 540, 245, 150);
        infoHeader.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        infoHeader.align(Align.center);
        infoHeader.setSkin(skin);
        stage.addActor(infoHeader);
        infoHeader.setVisible(false);
        infoHeader.debug();
	}
	public int show() {
		nameTable.setVisible(true);
		int returnValue = drawShipsList();
		infoTable.clear();
		float vpadding = GameConstants.hToRelative(10);
		manager.getShipInfos().get(selectedShipInfo).drawShipInfo(infoTable, skin, markColor, normalColor, (int)infoTable.getWidth(), vpadding);
		infoScroller.setScrollY(0);
		infoScroller.setVisible(true);
		infoHeader.clear();
		//TODO: add graphics and name
		infoHeader.setVisible(true);
		//TODO: draw buttons
		return returnValue;
	}
	private int drawShipsList() {
		shipListScrollTable.clear();
		shipItems.clear();
		Research research = playerRace.getEmpire().getResearch();
		int researchLevels[] = { research.getBioTech(), research.getEnergyTech(), research.getComputerTech(), research.getPropulsionTech(), research.getConstructionTech(), research.getWeaponTech() };
        int pad = (int)GameConstants.wToRelative(7);
		for(int i = 0; i < manager.getShipInfos().size; i++) {
			ShipInfo si = manager.getShipInfos().get(i);
			if(si.getRace() == playerRace.getRaceShipNumber())
				if(!si.isStation())
					if(si.isThisShipBuildableNow(researchLevels)) {
						boolean foundObsolete = false;
						for(int m = 0; m < manager.getShipInfos().size; m++) {
							ShipInfo info = manager.getShipInfos().get(m);
							if(info.getRace() == playerRace.getRaceShipNumber())
								if(info.getObsoletesClass().equals(si.getShipClass()))
									if(info.isThisShipBuildableNow(researchLevels)) {
										foundObsolete = true;
										break;
									}
						}
						if(foundObsolete)
							continue;

				        Button.ButtonStyle bs  = new Button.ButtonStyle();
				        Button button = new Button(bs);
						button.align(Align.left);
						button.setSkin(skin);

			            button.add().width(pad);
		                Label slabel = new Label(si.getShipClass(), skin, "normalFont", Color.WHITE);
			            slabel.setUserObject(i);
		                slabel.setColor(normalColor);
			            button.add(slabel).width((int) (shipListScroller.getWidth() - pad * 2));
			            button.add().width(pad);
			            button.setUserObject(slabel);
			            ActorGestureListener gestureListener = new ActorGestureListener() {
			                @Override
			                public void tap(InputEvent event, float x, float y, int count, int button) {
			                    Button b = (Button)event.getListenerActor();
			                    markShipListSelected(b);
			                    selectedShipInfo = getShips(b);
			                    manager.getScreen().show();
			                }
			            };
			            button.addListener(gestureListener);

						shipListScrollTable.addActor(button);
						shipItems.add(button);
					}
		}
		shipListScroller.setVisible(true);

		stage.draw();
		Button btn = null;
        if (selectedShipInfo != -1) {
            for (Button b : shipItems) {
                if (selectedShipInfo == getShips(b)) {
                    btn = b;
                    break;
                }
            }
        }
        if(btn == null) {
            if(shipItems.size > 0) {
                btn = shipItems.get(0);
                selectedShipInfo = getShips(btn);
            }
        }
        if(btn != null)
            markShipListSelected(btn);

        return selectedShipInfo;
	}
	public void hide() {
		nameTable.setVisible(false);
		shipListScroller.setVisible(false);
		infoScroller.setVisible(false);
		infoHeader.setVisible(false);
	}
    private void markShipListSelected(Button b) {
        if(shipSelection != null) {
        	shipSelection.getStyle().up = null;
        	shipSelection.getStyle().down = null;
            ((Label)shipSelection.getUserObject()).setColor(oldColor);
        }
        if(b == null)
            b = shipSelection;
        Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        oldColor = new Color(((Label)b.getUserObject()).getColor());
        ((Label)b.getUserObject()).setColor(markColor);
        shipSelection = b;
    }
    private int getShips(Button b) {
        return (Integer)((Label)b.getUserObject()).getUserObject();
    }
}
