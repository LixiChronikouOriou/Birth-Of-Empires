package com.blotunga.bote.ui.researchview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ResearchType;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.races.Research;
import com.blotunga.bote.ui.screens.ResearchScreen;
import com.blotunga.bote.utils.PercentageWidget;
import com.blotunga.bote.utils.ValueChangedEvent;

public class ResearchWidget implements ValueChangedEvent {
    private ResourceManager manager;
    private Skin skin;
    private Major playerRace;
    private Table widgetTable;
    private ResearchType type;
    private Color normalColor;
    private Array<String> loadedTextures;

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
