package com.blotunga.bote.ui.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ui.databaseview.DatabaseMainButtonType;
import com.blotunga.bote.ui.databaseview.DatabaseObjectButtonType;

public class DatabaseScreen extends ZoomableScreen {
    private ScreenManager manager;
    private Table nameTable;
    private Table mainButtonTable;
    private Table buttonTable; // the buttons with the different fields/object types
    private Image objectImage; // image of the selected object
    private ScrollPane objectList; //holds the currently affected objects
    private ScrollPane stats; //holds the stats of the object
    private ScrollPane description; //holds the description of the object
    private int buttonHeight;
    private int buttonWidth;
    private int vpad;
    private int hpad;
    private TextButtonStyle buttonStyle;

    public DatabaseScreen(ScreenManager screenManager) {
        super(screenManager, "top5menu", "researchV3");
        this.manager = screenManager;
        Major playerRace = screenManager.getRaceController().getPlayerRace();
        Color normalColor = playerRace.getRaceDesign().clrNormalText;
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
        rect = GameConstants.coordsToRelative(55, 480, 160, 400);
        buttonTable.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        buttonTable.align(Align.center);
        mainStage.addActor(buttonTable);
        buttonTable.setVisible(false);

        objectImage = new Image();
        rect = GameConstants.coordsToRelative(250, 480, 300, 200);
        objectImage.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        mainStage.addActor(objectImage);
        objectImage.setVisible(false);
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
        buttonTable.setVisible(true);
        objectImage.setVisible(true);
        buttonTable.debug();
        mainButtonTable.debug();
        objectImage.setDrawable(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate("graphics/buildings/ada_b.png"))));//TODO: test CODE - remove
    }

    @Override
    public void hide() {
        super.hide();
        nameTable.setVisible(false);
        mainButtonTable.setVisible(false);
        buttonTable.setVisible(false);
        objectImage.setVisible(false);
    }

    @Override
    public void setSubMenu(int id) {
    }
}
