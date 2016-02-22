package com.blotunga.bote.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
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
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ResearchType;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ships.ShipInfo;
import com.blotunga.bote.starsystem.BuildingInfo;
import com.blotunga.bote.troops.TroopInfo;
import com.blotunga.bote.ui.databaseview.DatabaseMainButtonType;
import com.blotunga.bote.ui.databaseview.DatabaseObjectButtonType;
import com.blotunga.bote.utils.ui.BaseTooltip;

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
    private ResearchType selectedResearchType;
    private IntArray researchBuildings;
    private IntArray developmentBuildings;
    private IntArray foodBuildings;
    private IntArray energyBuildings;
    private IntArray defenseBuildings;
    private IntArray resourceBuildings;

    //tooltip
    private Color tooltipHeaderColor;
    private Color tooltipTextColor;
    private String tooltipHeaderFont = "xlFont";
    private String tooltipTextFont = "largeFont";
    private Texture tooltipTexture;

    public DatabaseScreen(ScreenManager screenManager) {
        super(screenManager, "top5menu", "researchV3");
        this.manager = screenManager;
        playerRace = screenManager.getRaceController().getPlayerRace();
        selectTexture = manager.getUiTexture("listselect");
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor = playerRace.getRaceDesign().clrListMarkTextColor;
        tooltipHeaderColor = playerRace.getRaceDesign().clrListMarkTextColor;
        tooltipTextColor = playerRace.getRaceDesign().clrNormalText;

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
            button.setUserObject(DatabaseMainButtonType.values()[i]);
            mainButtonTable.add(button).spaceLeft(hpad).height(buttonHeight).width(buttonWidth);
            button.addListener(new ClickListener() {
               @Override
                public void clicked(InputEvent event, float x, float y) {
                   setToSelection((DatabaseMainButtonType) event.getListenerActor().getUserObject());
                   hide(); //redraw...
                   show();
                }
            });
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
        tooltipTexture = manager.getAssetManager().get(GameConstants.UI_BG_ROUNDED);
        objectImage.setUserObject(BaseTooltip.createTableTooltip(objectImage, tooltipTexture).getActor());

        descriptionTable = new Table();
        descriptionTable.align(Align.top);
        description = new ScrollPane(descriptionTable);
        description.setScrollingDisabled(true, false);
        rect = GameConstants.coordsToRelative(225, 300, 300, 220);
        description.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        mainStage.addActor(description);
        description.setVisible(false);

        statsTable = new Table();
        statsTable.align(Align.top);
        stats = new ScrollPane(statsTable);
        stats.setScrollingDisabled(true, false);
        rect = GameConstants.coordsToRelative(535, 500, 300, 420);
        stats.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        mainStage.addActor(stats);
        stats.setVisible(false);

        objectTable = new Table();
        objectTable.align(Align.top);
        objectList = new ScrollPane(objectTable);
        objectList.setScrollingDisabled(true, false);
        rect = GameConstants.coordsToRelative(845, 500, 300, 420);
        objectList.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        mainStage.addActor(objectList);
        objectList.setVisible(false);

        objectsOrTech = DatabaseMainButtonType.TECH_FIELDS;
        selectedObjectType = DatabaseObjectButtonType.RESEARCH;
        selectedResearchType = ResearchType.BIO;

        researchBuildings = new IntArray();
        developmentBuildings = new IntArray();
        foodBuildings = new IntArray();
        energyBuildings = new IntArray();
        defenseBuildings = new IntArray();
        resourceBuildings = new IntArray();
        populateBuildingsLists();
    }

    @Override
    public void show() {
        super.show();
        nameTable.setVisible(true);
        mainButtonTable.setVisible(true);
        buttonTable.clear();
        objectTable.clear();
        descriptionTable.clear();
        statsTable.clear();

        if(objectsOrTech == DatabaseMainButtonType.OBJECT_DATABASE) {
            for(int i = 0; i < DatabaseObjectButtonType.values().length; i++) {
                TextButton button = new TextButton(StringDB.getString(DatabaseObjectButtonType.values()[i].getLabel()), buttonStyle);
                button.setUserObject(DatabaseObjectButtonType.values()[i]);
                buttonTable.add(button).spaceBottom(vpad).width(buttonTable.getWidth()).height(buttonHeight);
                buttonTable.row();
                button.addListener(new ClickListener() {
                    @Override
                     public void clicked(InputEvent event, float x, float y) {
                        setToSelection((DatabaseObjectButtonType) event.getListenerActor().getUserObject());
                        hide(); //redraw...
                        show();
                     }
                 });
            }

            populateObjectList();
        } else if (objectsOrTech == DatabaseMainButtonType.TECH_FIELDS) {
            for(int i = 0; i < ResearchType.UNIQUE.getType(); i++) {
                TextButton button = new TextButton(StringDB.getString(ResearchType.fromIdx(i).getKey()), buttonStyle);
                button.setUserObject(ResearchType.fromIdx(i));
                buttonTable.add(button).spaceBottom(vpad).width(buttonTable.getWidth()).height(buttonHeight);
                buttonTable.row();
                button.addListener(new ClickListener() {
                    @Override
                     public void clicked(InputEvent event, float x, float y) {
                        setToSelection((ResearchType) event.getListenerActor().getUserObject());
                        hide(); //redraw...
                        show();
                     }
                 });
            }

            populateResearchList();
        }

        buttonTable.setVisible(true);
        objectImage.setVisible(true);
        description.setVisible(true);
        stats.setVisible(true);
        objectList.setVisible(true);

        //activate things
        setToSelection(objectsOrTech);
        if (objectsOrTech == DatabaseMainButtonType.OBJECT_DATABASE) {
            setToSelection(selectedObjectType);
            mainStage.draw();
            if (objectTable.getCells().size > 0) {
                showInfo((Button) objectTable.getCells().get(0).getActor());
                objectList.setScrollY(0);
                description.setScrollY(0);
                stats.setScrollY(0);
            }
        } else
            setToSelection(selectedResearchType);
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

    private void populateBuildingsLists() {
        Array<BuildingInfo> buildingsInfos = manager.getBuildingInfos();
        for (BuildingInfo bi : buildingsInfos)
            if (bi.getOwnerOfBuilding() == playerRace.getRaceBuildingNumber()) {
                int id = bi.getRunningNumber();
                if (bi.isResearchBuilding())
                    researchBuildings.add(id);
                else if (bi.isDevelopmentBuilding())
                    developmentBuildings.add(id);
                else if (bi.isFoodBuilding())
                    foodBuildings.add(id);
                else if (bi.isEnergyBuilding())
                    energyBuildings.add(id);
                else if (bi.isStrategicBuilding())
                    defenseBuildings.add(id);
                else if (bi.isResourceBuilding())
                    resourceBuildings.add(id);
                else
                    Gdx.app.error("DatabaseScreen", "Building " + bi.getBuildingName() + " is in no category");
            }
    }

    private void populateObjectList() {
        switch (selectedObjectType) {
            case RESEARCH:
                    for(int i = 0; i < researchBuildings.size; i++) {
                        int id = researchBuildings.get(i);
                        addObjectItem(manager.getBuildingInfo(id).getBuildingName(), id);
                    }
                break;
            case DEVELOPMENT:
                for(int i = 0; i < developmentBuildings.size; i++) {
                    int id = developmentBuildings.get(i);
                    addObjectItem(manager.getBuildingInfo(id).getBuildingName(), id);
                }
                break;
            case FOOD:
                for(int i = 0; i < foodBuildings.size; i++) {
                    int id = foodBuildings.get(i);
                    addObjectItem(manager.getBuildingInfo(id).getBuildingName(), id);
                }
                break;
            case ENERGY:
                for(int i = 0; i < energyBuildings.size; i++) {
                    int id = energyBuildings.get(i);
                    addObjectItem(manager.getBuildingInfo(id).getBuildingName(), id);
                }
                break;
            case DEFENSE:
                for(int i = 0; i < defenseBuildings.size; i++) {
                    int id = defenseBuildings.get(i);
                    addObjectItem(manager.getBuildingInfo(id).getBuildingName(), id);
                }
                break;
            case RESOURCE:
                for(int i = 0; i < resourceBuildings.size; i++) {
                    int id = resourceBuildings.get(i);
                    addObjectItem(manager.getBuildingInfo(id).getBuildingName(), id);
                }
                break;
            case SHIPS:
                Array<ShipInfo> ships = manager.getShipInfos();
                for(int i = 0; i < ships.size; i++) {
                    ShipInfo si = ships.get(i);
                    if(si.getRace() == playerRace.getRaceShipNumber()) {
                        addObjectItem(si.getShipClass(), si.getID());
                    }
                }
                break;
            case TROOPS:
                Array<TroopInfo> troops = manager.getTroopInfos();
                for(int i = 0; i < troops.size; i++) {
                    TroopInfo ti = troops.get(i);
                    if(ti.getOwner().equals(playerRace.getRaceId())) {
                        addObjectItem(ti.getName(), ti.getID() + 20000);
                    }
                }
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
                Button b = (Button) event.getListenerActor();
                showInfo(b);
            }
        };
        button.addListener(gestureListener);
        objectTable.add(button);
        objectTable.row();
    }

    private void showInfo(Button b) {
        markObjectListSelected(b);
        int id = getObjectId(b);
        if (id < 10000)
            showBuildingInfo(id);
        else if (id < 20000)
            showShipInfo(id - 10000);
        else
            showTroopInfo(id - 20000);
    }

    private void showBuildingInfo(int index) {
        BuildingInfo bi = manager.getBuildingInfo(index);
        String imageName = "graphics/buildings/" + bi.getGraphicFileName() + ".png";
        objectImage.setDrawable(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate(imageName))));
        statsTable.clear();
        bi.drawBuildingInfo(statsTable, skin, normalColor, markColor, stats.getWidth(), vpad);
        showDescription(descriptionTable, bi.getBuildingDescription());
        bi.getTooltip((Table) objectImage.getUserObject(), skin, tooltipHeaderFont, tooltipHeaderColor, tooltipTextFont, tooltipTextColor);
    }

    private void showShipInfo(int index) {
        ShipInfo si = manager.getShipInfos().get(index);
        String imageName = "graphics/ships/" + si.getShipImageName() + ".png";
        objectImage.setDrawable(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate(imageName))));
        statsTable.clear();
        Label nameLabel = new Label(si.getShipClass(), skin, "normalFont", markColor);
        nameLabel.setWrap(true);
        nameLabel.setAlignment(Align.center);
        statsTable.add(nameLabel).width(stats.getWidth());
        statsTable.row();
        si.drawShipInfo(statsTable, skin, markColor, normalColor, stats.getWidth(), 0, 2);
        showDescription(descriptionTable, si.getDescription());
        si.getTooltip(null, (Table) objectImage.getUserObject(), skin, tooltipHeaderFont, tooltipHeaderColor, tooltipTextFont, tooltipTextColor);
    }

    private void showTroopInfo(int index) {
        TroopInfo ti = manager.getTroopInfos().get(index);
        String imageName = "graphics/troops/" + ti.getGraphicFile() + ".png";
        objectImage.setDrawable(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate(imageName))));
        statsTable.clear();
        ti.drawTroopInfo(playerRace.getEmpire().getResearch().getResearchInfo(), statsTable, skin, normalColor, markColor, stats.getWidth(), vpad);
        showDescription(descriptionTable, ti.getDescription());
        ti.getTooltip((Table) objectImage.getUserObject(), skin, tooltipHeaderFont, tooltipHeaderColor, tooltipTextFont, tooltipTextColor);
    }

    private void populateResearchList() {
        String imageName = "graphics/research/" + selectedResearchType.getImgName() + ".png";
        objectImage.setDrawable(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate(imageName))));
        //TODO:
    }

    private void showDescription(Table table, String text) {
        table.clear();
        Label descLabel = new Label(text, skin, "normalFont", normalColor);
        descLabel.setWrap(true);
        descLabel.setAlignment(Align.center);
        table.add(descLabel).width(description.getWidth());
    }

    private boolean needEnabled(DatabaseMainButtonType type) {
        if (type == objectsOrTech)
            return false;
        return true;
    }

    private void setToSelection(DatabaseMainButtonType selected) {
        objectsOrTech = selected;
        for (int i = 0; i < mainButtonTable.getCells().size; i++) {
            TextButton button = (TextButton) mainButtonTable.getCells().get(i).getActor();
            if (!needEnabled(DatabaseMainButtonType.values()[i])) {
                button.setDisabled(true);
                skin.setEnabled(button, false);
            } else {
                button.setDisabled(false);
                skin.setEnabled(button, true);
            }
        }
    }

    private boolean needEnabled(DatabaseObjectButtonType type) {
        if (type == selectedObjectType)
            return false;
        return true;
    }

    private void setToSelection(DatabaseObjectButtonType selected) {
        selectedObjectType = selected;
        for (int i = 0; i < buttonTable.getCells().size; i++) {
            TextButton button = (TextButton) buttonTable.getCells().get(i).getActor();
            if (!needEnabled(DatabaseObjectButtonType.values()[i])) {
                button.setDisabled(true);
                skin.setEnabled(button, false);
            } else {
                button.setDisabled(false);
                skin.setEnabled(button, true);
            }
        }
    }

    private boolean needEnabled(ResearchType type) {
        if (type == selectedResearchType)
            return false;
        return true;
    }

    private void setToSelection(ResearchType selected) {
        selectedResearchType = selected;
        for (int i = 0; i < buttonTable.getCells().size; i++) {
            TextButton button = (TextButton) buttonTable.getCells().get(i).getActor();
            if (!needEnabled(ResearchType.fromIdx(i))) {
                button.setDisabled(true);
                skin.setEnabled(button, false);
            } else {
                button.setDisabled(false);
                skin.setEnabled(button, true);
            }
        }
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
