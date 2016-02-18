package com.blotunga.bote.ui.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.starsystem.BuildingInfo;
import com.blotunga.bote.ui.databaseview.DatabaseMainButtonType;
import com.blotunga.bote.ui.databaseview.DatabaseObjectButtonType;

public class DatabaseScreen extends ZoomableScreen {
    private ScreenManager manager;
    private Major playerRace;
    private Table nameTable;
    private Table mainButtonTable;
    private Table buttonTable; // the buttons with the different fields/object types
    private Image objectImage; // image of the selected object
    private Table objectTable;
    private ScrollPane objectList; //holds the currently affected objects
    private Table statsTable;
    private ScrollPane stats; //holds the stats of the object
    private Table descriptionTable;
    private ScrollPane description; //holds the description of the object
    private int buttonHeight;
    private int buttonWidth;
    private int vpad;
    private int hpad;
    private TextButtonStyle buttonStyle;
    private Button objectSelection = null;
    private Color normalColor;
    private Color markColor;
    private Color oldColor;
    private TextureRegion selectTexture;
    private DatabaseMainButtonType objectsOrTech;
    private DatabaseObjectButtonType selectedObjectType;

    public DatabaseScreen(ScreenManager screenManager) {
        super(screenManager, "top5menu", "researchV3");
        this.manager = screenManager;
        playerRace = screenManager.getRaceController().getPlayerRace();
        selectTexture = manager.getUiTexture("listselect");
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor = playerRace.getRaceDesign().clrListMarkTextColor;

        float xOffset = sidebarLeft.getPosition().getWidth();
        float yOffset = (int) bottomHeight;
        vpad = (int) GameConstants.hToRelative(15);
        hpad = (int) GameConstants.wToRelative(160);
        buttonHeight = (int) GameConstants.hToRelative(35);
        buttonWidth = (int) GameConstants.wToRelative(160);
        buttonStyle = skin.get("default", TextButtonStyle.class);

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(400, 800, 400, 40);
        nameTable.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        mainStage.addActor(nameTable);
        nameTable.add(StringDB.getString("BTN_DATABASE"), "hugeFont", normalColor);
        nameTable.setVisible(false);

        mainButtonTable = new Table();
        rect = GameConstants.coordsToRelative(362, 560, 480, 35);
        mainButtonTable.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        mainButtonTable.align(Align.center);
        mainStage.addActor(mainButtonTable);
        mainButtonTable.setVisible(false);
        for(int i = 0; i < DatabaseMainButtonType.values().length; i++) {
            TextButton button = new TextButton(StringDB.getString(DatabaseMainButtonType.values()[i].getLabel()), buttonStyle);
            mainButtonTable.add(button).spaceLeft(hpad).height(buttonHeight).width(buttonWidth);
            //TODO: add listeners
        }

        buttonTable = new Table();
        rect = GameConstants.coordsToRelative(55, 500, 160, 420);
        buttonTable.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        buttonTable.align(Align.center);
        mainStage.addActor(buttonTable);
        buttonTable.setVisible(false);

        objectImage = new Image();
        rect = GameConstants.coordsToRelative(225, 500, 300, 200);
        objectImage.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        mainStage.addActor(objectImage);
        objectImage.setVisible(false);

        descriptionTable = new Table();
        description = new ScrollPane(descriptionTable);
        rect = GameConstants.coordsToRelative(225, 300, 300, 220);
        description.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        mainStage.addActor(description);
        description.setVisible(false);

        statsTable = new Table();
        stats = new ScrollPane(statsTable);
        rect = GameConstants.coordsToRelative(535, 500, 300, 420);
        stats.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        mainStage.addActor(stats);
        stats.setVisible(false);

        objectTable = new Table();
        objectTable.align(Align.top);
        objectList = new ScrollPane(objectTable);
        rect = GameConstants.coordsToRelative(845, 500, 300, 420);
        objectList.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        mainStage.addActor(objectList);
        objectList.setVisible(false);

        objectsOrTech = DatabaseMainButtonType.OBJECT_DATABASE; //objects by default for now, TODO: change
        selectedObjectType = DatabaseObjectButtonType.DEFENSE;
    }

    @Override
    public void show() {
        super.show();
        nameTable.setVisible(true);
        mainButtonTable.setVisible(true);
        buttonTable.clear();
        for(int i = 0; i < DatabaseObjectButtonType.values().length; i++) {
            TextButton button = new TextButton(StringDB.getString(DatabaseObjectButtonType.values()[i].getLabel()), buttonStyle);
            buttonTable.add(button).spaceBottom(vpad).width(buttonTable.getWidth()).height(buttonHeight);
            buttonTable.row();
            //TODO: add listeners
        }

        if(objectsOrTech == DatabaseMainButtonType.OBJECT_DATABASE)
            populateObjectList();
        //TODO: tech list
        buttonTable.setVisible(true);
        objectImage.setVisible(true);
        description.setVisible(true);
        stats.setVisible(true);
        objectList.setVisible(true);
        buttonTable.debug();
        mainButtonTable.debug();
        descriptionTable.debug();
        statsTable.debug();
        objectTable.debug();
        objectImage.setDrawable(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate("graphics/buildings/ada_b.png"))));//TODO: test CODE - remove
    }

    @Override
    public void hide() {
        super.hide();
        nameTable.setVisible(false);
        mainButtonTable.setVisible(false);
        buttonTable.setVisible(false);
        description.setVisible(false);
        objectImage.setVisible(false);
        stats.setVisible(false);
        objectList.setVisible(false);
    }

    @Override
    public void setSubMenu(int id) {
    }

    private void populateObjectList() {
        objectTable.clear();
        Array<BuildingInfo> buildingsInfos = manager.getBuildingInfos();
        switch (selectedObjectType) {
            case RESEARCH:
                for(BuildingInfo bi : buildingsInfos)
                    if(bi.getOwnerOfBuilding() == playerRace.getRaceBuildingNumber()
                        && bi.isResearchBuilding())
                            addObjectItem(bi.getBuildingName(), bi.getRunningNumber());
                break;
            case DEVELOPMENT:
                for(BuildingInfo bi : buildingsInfos)
                    if(bi.getOwnerOfBuilding() == playerRace.getRaceBuildingNumber()
                        && bi.isDevelopmentBuilding())
                            addObjectItem(bi.getBuildingName(), bi.getRunningNumber());
                break;
            case FOOD:
                for(BuildingInfo bi : buildingsInfos)
                    if(bi.getOwnerOfBuilding() == playerRace.getRaceBuildingNumber()
                        && (bi.getFoodProd() > 0 || bi.getFoodBonus() > 0))
                            addObjectItem(bi.getBuildingName(), bi.getRunningNumber());
                break;
            case ENERGY:
                for(BuildingInfo bi : buildingsInfos)
                    if(bi.getOwnerOfBuilding() == playerRace.getRaceBuildingNumber()
                        && (bi.getEnergyProd() > 0 || bi.getEnergyBonus() > 0))
                            addObjectItem(bi.getBuildingName(), bi.getRunningNumber());
                break;
            case DEFENSE:
                for(BuildingInfo bi : buildingsInfos)
                    if(bi.getOwnerOfBuilding() == playerRace.getRaceBuildingNumber()
                        && bi.isStrategicBuilding())
                            addObjectItem(bi.getBuildingName(), bi.getRunningNumber());
                break;
            default:
                break;
        }
    }

    private void addObjectItem(String name, int id) {
        Button.ButtonStyle bs = new Button.ButtonStyle();
        Button button = new Button(bs);
        button.align(Align.center);
        button.setSkin(skin);
        Label objectLabel = new Label(name, skin, "largeFont", Color.WHITE);
        objectLabel.setAlignment(Align.center);
        objectLabel.setColor(normalColor);
        objectLabel.setUserObject(id);
        button.add(objectLabel).width(objectList.getWidth());
        button.setUserObject(objectLabel);
        ActorGestureListener gestureListener = new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                //TODO:
            }
        };
        button.addListener(gestureListener);
        objectTable.add(button);
        objectTable.row();
    }

    private void markObjectListSelected(Button b) {
        if (objectSelection != null) {
            objectSelection.getStyle().up = null;
            objectSelection.getStyle().down = null;
            ((Label) objectSelection.getUserObject()).setColor(oldColor);
        }
        if (b == null)
            b = objectSelection;
        Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        oldColor = new Color(((Label) b.getUserObject()).getColor());
        ((Label) b.getUserObject()).setColor(markColor);
        objectSelection = b;
    }

    private int getObjectId(Button b) {
        return (Integer) (((Label) b.getUserObject()).getUserObject());
    }
}
