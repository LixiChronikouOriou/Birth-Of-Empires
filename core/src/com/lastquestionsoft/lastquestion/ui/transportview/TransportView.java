package com.lastquestionsoft.lastquestion.ui.transportview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;

public class TransportView {
	private ScreenManager manager;
	private Skin skin;
    private Major playerRace;
    private Color normalColor;
    private Color markColor;
    private TextButtonStyle plusStyle;
    private TextButtonStyle minusStyle;
    private Table nameTable;
    private Table resourceTable;
    private boolean inOwnSystem;
    private Table headerTable;

    public TransportView(ScreenManager manager, Stage stage, Skin skin, float xOffset) {
    	this.manager = manager;
    	this.skin = skin;
		playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;
		inOwnSystem = false;

        plusStyle = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
        plusStyle.up = skin.getDrawable("buttonplus");
        plusStyle.down = skin.getDrawable("buttonplusa");
        plusStyle.over = skin.getDrawable("buttonplus");

		minusStyle = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
        minusStyle.up = skin.getDrawable("buttonminus");
        minusStyle.down = skin.getDrawable("buttonminusa");
        minusStyle.over = skin.getDrawable("buttonminus");

	    nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(285, 810, 602, 60);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
        nameTable.setVisible(false);

        resourceTable = new Table();
        rect = GameConstants.coordsToRelative(330, 667, 530, 360);
        resourceTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        resourceTable.align(Align.top);
        resourceTable.setSkin(skin);
        resourceTable.setVisible(false);
        stage.addActor(resourceTable);

        headerTable = new Table();
        rect = GameConstants.coordsToRelative(350, 725, 490, 25);
        headerTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        headerTable.align(Align.top);
        headerTable.setSkin(skin);
        headerTable.setVisible(false);
        stage.addActor(headerTable);
	}
	public void show() {
		nameTable.clear();
		StarSystem ss = manager.getUniverseMap().getCurrentStarSystem();
		String systemOwner = ss.getOwnerId();
		String shipOwner = manager.getUniverseMap().getCurrentShip().getOwnerId();
		inOwnSystem = systemOwner.equals(shipOwner);
		String text = StringDB.getString("TRANSPORT_MENUE") + " ";
		if(systemOwner.equals(shipOwner))
			text += ss.getName();
		else
			text += StringDB.getString("SHIP");
		nameTable.add(text, "hugeFont", normalColor);
		nameTable.setVisible(true);

    	headerTable.clear();
    	text = inOwnSystem ? StringDB.getString("SYSTEM_STORAGE") : "";
    	Label l = new Label(text, skin, "normalFont", markColor);
    	l.setAlignment(Align.left);
    	headerTable.add(l).width((int)(headerTable.getWidth()/2));
    	text = StringDB.getString("SHIP_STORAGE");
    	l = new Label(text, skin, "normalFont", markColor);
    	l.setAlignment(Align.right);
    	headerTable.add(l).width((int)(headerTable.getWidth()/2));
    	headerTable.setVisible(true);

    	float vPadding = GameConstants.hToRelative(30);
		resourceTable.clear();
    	for(int i = ResourceTypes.TITAN.getType(); i <= ResourceTypes.DERITIUM.getType(); i++) {
    		ResourceTypes rt = ResourceTypes.fromResourceTypes(i);
    		if(i != 0)
    			resourceTable.row().spaceTop(vPadding);
    		drawResourceItem(0, 0, rt);
    	}
    	resourceTable.setVisible(true);
	}
	private void drawResourceItem(int valueLeft, int valueRight, ResourceTypes rt) {
		Ships ship = manager.getUniverseMap().getCurrentShip();
    	StarSystem ss = manager.getUniverseMap().getCurrentStarSystem();
		float buttonHeight = GameConstants.hToRelative(35);
    	float hPadding = GameConstants.wToRelative(50);
    	float textWidth = GameConstants.wToRelative(120);
        TextButton minusButton = new TextButton("", minusStyle);
        minusButton.setUserObject(rt);
		minusButton.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
			}
		});
		if(!inOwnSystem)
			minusButton.setVisible(false);
		resourceTable.add(minusButton).width(buttonHeight).height(buttonHeight).spaceRight(hPadding);
		String text = "";
		if(inOwnSystem)
			text = "" + ss.getResourceStore(rt.getType());
		Label l = new Label(text, skin, "normalFont", normalColor);
		l.setAlignment(Align.left);
		resourceTable.add(l).width(textWidth);
		text = StringDB.getString(rt.getName());
		l = new Label(text, skin, "normalFont", markColor);
		l.setAlignment(Align.center);
		resourceTable.add(l).width(textWidth);
		int res = ship.getLoadedResources(rt.getType());
		for(int i = 0; i < ship.getFleetSize(); i++)
			res += ship.getFleet().getAt(i).getLoadedResources(res);
		text = "" + res;
		l = new Label(text, skin, "normalFont", normalColor);
		l.setAlignment(Align.right);
		resourceTable.add(l).width(textWidth);
        TextButton plusButton = new TextButton("", plusStyle);
        plusButton.setUserObject(rt);
        plusButton.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
			}
		});
		if(!inOwnSystem)
			plusButton.setVisible(false);
        resourceTable.add(plusButton).width(buttonHeight).height(buttonHeight).spaceLeft(hPadding);
	}
	public void hide() {
		nameTable.setVisible(false);
		resourceTable.setVisible(false);
	}
}
