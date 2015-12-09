package com.blotunga.bote.ui.researchview;

import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ResearchType;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.races.Research;
import com.blotunga.bote.ships.ShipInfo;
import com.blotunga.bote.starsystem.BuildingInfo;
import com.blotunga.bote.troops.TroopInfo;
import com.blotunga.bote.ui.screens.ResearchScreen;
import com.blotunga.bote.utils.PercentageWidget;
import com.blotunga.bote.utils.ValueChangedEvent;
import com.blotunga.bote.utils.ui.BaseTooltip;
import com.blotunga.bote.utils.ui.LongPressTooltip;
import com.blotunga.bote.utils.ui.Tooltip;

public class ResearchWidget implements ValueChangedEvent {
    private ResourceManager manager;
    private Skin skin;
    private Major playerRace;
    private Table widgetTable;
    private ResearchType type;
    private Color normalColor;
    private Array<String> loadedTextures;
    private BaseTooltip<Table> longPressTooltip;

    public ResearchWidget(Rectangle rect, ResourceManager manager, Stage stage, Skin skin, ResearchType rt) {
        this.manager = manager;
        this.skin = skin;
        this.type = rt;
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;

        loadedTextures = new Array<String>();

        widgetTable = new Table();
        widgetTable.setSkin(skin);
        widgetTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        widgetTable.setVisible(false);
        stage.addActor(widgetTable);

        Table tooltipTable = new Table();
        if(Gdx.app.getType() == ApplicationType.Android) {
            longPressTooltip = new LongPressTooltip<Table>(tooltipTable);
            longPressTooltip.setInstant(true);
        } else {
            longPressTooltip = new Tooltip<Table>(tooltipTable);     
            longPressTooltip.setInstant(false);
        }
    }

    public void show() {
        widgetTable.clear();
        widgetTable.setVisible(true);
        Research research = playerRace.getEmpire().getResearch();
        String text = "";
        if (type != ResearchType.UNIQUE)
            text = research.getResearchInfo().getTechName(type.getType());
        else
            text = research.getResearchInfo().getCurrentResearchComplex().getComplexName();
        widgetTable.add(text, "mediumFont", normalColor);
        widgetTable.row();
        String path = "graphics/research/" + type.getImgName() + ".png";
        Image image = new Image(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate(path))));
        image.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                Research research = playerRace.getEmpire().getResearch();
                ((ResearchScreen) manager.getScreen()).showBottomView(type);
                if (count >= 2) {
                    research.setLock(type, !research.getLockStatus(type));
                    show();
                }
            }
        });
        float imgWidth = GameConstants.wToRelative(120);
        float imgHeight = imgWidth / 1.2f;
        widgetTable.add(image).width((int) imgWidth).height((int) imgHeight);
        widgetTable.row();
        text = research.getLockStatus(type) ? StringDB.getString("LOCKED") : StringDB.getString("UNLOCKED");
        widgetTable.add(text, "mediumFont", Color.WHITE);
        widgetTable.row();
        text = String.format("%s: %d%%", StringDB.getString("PROGRESS"),
                research.getProgress(type, manager.getGamePreferences().researchSpeedFactor));
        widgetTable.add(text, "mediumFont", normalColor);
        widgetTable.row();
        text = String.format("%s: %d%%", StringDB.getString("ASSIGNMENT"), research.getPercentage(type));
        widgetTable.add(text, "mediumFont", normalColor);
        widgetTable.row();
        Texture texture = manager.getAssetManager().get("graphics/ui/line.png");
        texture.setFilter(TextureFilter.Linear, TextureFilter.Linear); //for some reason Linear filtering looks better for these than mipmaps
        TextureRegion dr = new TextureRegion(texture);

        float bheight = GameConstants.hToRelative(20);
        float pad = GameConstants.wToRelative(2);
        float bwidth = Math.round(GameConstants.wToRelative(10)) - (int) pad;
        PercentageWidget pcwidget = new PercentageWidget(0, skin, bwidth, bheight, pad, 20, 0, 100,
                research.getPercentage(type), dr, this);
        widgetTable.add(pcwidget.getWidget());
        loadedTextures.add(path);

        if(type != ResearchType.UNIQUE) {
            image.addListener(longPressTooltip.getListener());
            generateTooltip();
        }
    }

    public void generateTooltip(){
        Research research = playerRace.getEmpire().getResearch();
        Table table = longPressTooltip.getActor();
        Color headColor = Color.BLUE;
        Color textColor = Color.BLACK;
        Color backgroundColor = Color.YELLOW;
        String headerFont = "xxlFont";
        String textFont = "xlFont";

        table.clear();
        float vpad = GameConstants.hToRelative(20);
        float hpad = GameConstants.wToRelative(20);
        table.pad(vpad, hpad, vpad, hpad);
        Texture texture = manager.getAssetManager().get("graphics/ui/workerselect.png");
        texture.setFilter(TextureFilter.Linear, TextureFilter.Linear); //for some reason Linear filtering looks better for these than mipmaps
        Sprite sp = new Sprite(texture);
        sp.setColor(backgroundColor);
        SpriteDrawable dr = new SpriteDrawable(sp);
        table.setBackground(dr);

        int[] researchLevels = research.getResearchLevels();
        researchLevels[type.getType()] += 1;
        Array<BuildingInfo> newBuildings = new Array<BuildingInfo>();
        Array<ShipInfo> newShips = new Array<ShipInfo>();
        Array<TroopInfo> newTroops = new Array<TroopInfo>();
        for(int i = 0; i < manager.getBuildingInfos().size; i++) {
            BuildingInfo buildingInfo = manager.getBuildingInfos().get(i);
            if(buildingInfo.getOwnerOfBuilding() == playerRace.getRaceBuildingNumber()) {
                if(buildingInfo.isBuildingBuildableNow(researchLevels)){
                    int techLevel = buildingInfo.getNeededTechLevel(type);
                    if(techLevel != -1 && techLevel == researchLevels[type.getType()])
                        newBuildings.add(buildingInfo);
                }
            }
        }

        for(int i = 0; i < manager.getShipInfos().size; i++) {
            ShipInfo shipInfo = manager.getShipInfos().get(i);
            if(shipInfo.getRace() == playerRace.getRaceShipNumber())
                if(shipInfo.isThisShipBuildableNow(researchLevels)) {
                    int techLevel = shipInfo.getNeededTechLevel(type);
                    if(techLevel != -1 && techLevel == researchLevels[type.getType()])
                        newShips.add(shipInfo);
                }
        }

        for(int i = 0; i < manager.getTroopInfos().size; i++) {
            TroopInfo troopInfo = manager.getTroopInfos().get(i);
            if(troopInfo.getOwner().equals(playerRace.getRaceId()))
                if(troopInfo.isThisTroopBuildableNow(researchLevels)) {
                    int techLevel = troopInfo.getNeededTechlevel(type.getType());
                    if(techLevel != -1 && techLevel == researchLevels[type.getType()])
                        newTroops.add(troopInfo);
                }
        }

        String text = StringDB.getString("NEW_TECHNOLOGY_ALLOWS");
        Label l = new Label(text, skin, headerFont, headColor);
        table.add(l);
        table.row();

        text = StringDB.getString("RESEARCHEVENT_NEWBUILDINGS");
        l = new Label(text, skin, textFont, headColor);
        table.add(l);
        table.row();
        for(int i = 0; i < newBuildings.size; i++) {
            text = newBuildings.get(i).getBuildingName();
            l = new Label(text, skin, textFont, textColor);
            table.add(l);
            table.row();
        }
        if(newBuildings.size == 0) {
            text = StringDB.getString("NONE");
            l = new Label(text, skin, textFont, textColor);
            table.add(l);
            table.row();
        }

        text = StringDB.getString("RESEARCHEVENT_NEWSHIPS_AND_TROOPS");
        l = new Label(text, skin, textFont, headColor);
        table.add(l);
        table.row();
        for(int i = 0; i < newShips.size; i++) {
            ShipInfo si = newShips.get(i);
            text = si.getShipClass() + "-" + StringDB.getString("CLASS") + " (" + si.getShipTypeAsString() + ")";
            l = new Label(text, skin, textFont, textColor);
            table.add(l);
            table.row();
        }
        for(int i = 0; i < newTroops.size; i++) {
            text = newTroops.get(i).getName();
            l = new Label(text, skin, textFont, textColor);
            table.add(l);
            table.row();
        }

        if(newShips.size == 0 && newTroops.size == 0) {
            text = StringDB.getString("NONE");
            l = new Label(text, skin, textFont, textColor);
            table.add(l);
        }
    }

    public void hide() {
        widgetTable.setVisible(false);
        for (String path : loadedTextures)
            if (manager.getAssetManager().isLoaded(path))
                manager.getAssetManager().unload(path);
    }

    @Override
    public void valueChanged(int typeID, int value) {
        //typeID is always 0 in this case
        Research research = playerRace.getEmpire().getResearch();
        research.setPercentage(type, value);
        manager.getScreen().show();
    }
}
