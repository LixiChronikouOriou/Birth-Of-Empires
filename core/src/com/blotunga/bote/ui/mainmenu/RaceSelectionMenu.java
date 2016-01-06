package com.blotunga.bote.ui.mainmenu;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.SndMgrValue;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ui.screens.MainMenu;
import com.blotunga.bote.utils.DynamicTextureManager;

public class RaceSelectionMenu implements Disposable {
    private ScreenManager manager;
    private Skin skin;
    private Image raceImage;
    private Image raceSymbol;
    private Pixmap labelBackground;
    private Table table;
    private TextButton backBtn;
    private TextButton contBtn;
    private TextureRegion labelTex;
    private Table raceDescriptionTable;

    public RaceSelectionMenu(final ScreenManager manager, Stage stage, Skin skin) {
        this.manager = manager;
        this.skin = skin;

        table = new Table();
        Rectangle rect = GameConstants.coordsToRelative(50, 650, 255, 600);
        table.setBounds(rect.x, rect.y, rect.width, rect.height);
        table.align(Align.topLeft);
        stage.addActor(table);

        raceImage = new Image();
        rect = GameConstants.coordsToRelative(400, 555, 300, 300);
        raceImage.setBounds(rect.x, rect.y, rect.width, rect.height);
        raceImage.setVisible(false);
        raceSymbol = new Image();
        rect = GameConstants.coordsToRelative(500, 660, 100, 100);
        raceSymbol.setBounds(rect.x, rect.y, rect.width, rect.height);
        raceSymbol.setVisible(false);
        rect = GameConstants.coordsToRelative(740, 605, 660, 420);
        labelBackground = new Pixmap(660, 340, Format.RGBA8888);
        labelBackground.setColor(new Color(0.1f, 0.1f, 0.1f, 0.5f));
        labelBackground.fill();
        labelTex = new TextureRegion(new Texture(labelBackground));
        DynamicTextureManager.register(labelTex, labelBackground);
        raceDescriptionTable = new Table();
        raceDescriptionTable.setBackground(new TextureRegionDrawable(labelTex));
        raceDescriptionTable.setBounds(rect.x, rect.y, rect.width, rect.height);
        raceDescriptionTable.setVisible(false);

        stage.addActor(raceImage);
        stage.addActor(raceSymbol);
        stage.addActor(raceDescriptionTable);

        backBtn = new TextButton(StringDB.getString("BTN_BACK", true), skin);
        backBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                ((MainMenu) manager.getScreen()).showMainMenu();
            }
        });

        rect = GameConstants.coordsToRelative(425, 240, 250, 55);
        contBtn = new TextButton(StringDB.getString("BTN_NEXT", true), skin);
        contBtn.setBounds(rect.x, rect.y, rect.width, rect.height);
        contBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                ((MainMenu) manager.getScreen()).showInitialSettingsMenu();
            }
        });
        contBtn.setVisible(false);
        stage.addActor(contBtn);
    }

    public void show() {
        backBtn.setVisible(true);
        table.clear();
        for (int i = 0; i < manager.getRaceController().getMajors().size; i++) {
            Major race = manager.getRaceController().getMajors().getValueAt(i);
            TextButton rb = new TextButton(race.getEmpireName(), skin);
            rb.setUserObject(race.getRaceId());
            rb.align(Align.left);
            rb.addListener(new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    manager.getRaceController().setPlayerRace((String) event.getListenerActor().getUserObject());
                    Major race = manager.getRaceController().getPlayerRace();
                    raceImage.setVisible(true);
                    String path = "graphics/races/" + race.getGraphicFileName() + ".png";
                    raceImage.setDrawable(new TextureRegionDrawable(new TextureRegion(manager
                            .loadTextureImmediate(path))));
                    raceSymbol.setDrawable(new TextureRegionDrawable(manager.getSymbolTextures(race.getRaceId())));
                    manager.getSoundManager().playSound(SndMgrValue.SNDMGR_MSG_RACESELECT, race.getPrefix());
                    contBtn.setVisible(true);

                    raceDescriptionTable.clear();
                    float vPad = GameConstants.hToRelative(10);
                    float hPad = GameConstants.wToRelative(10);
                    LabelStyle lstyle = new Label.LabelStyle();
                    lstyle.font = manager.getScaledFont();
                    Label raceDescription = new Label(race.getDescription(), lstyle);
                    raceDescription.setWrap(true);
                    raceSymbol.setVisible(true);
                    raceDescriptionTable.add(raceDescription).space(vPad, hPad, vPad, hPad).width(raceDescriptionTable.getWidth() - hPad * 2);
                    raceDescriptionTable.setVisible(true);
                }
            });
            table.add(rb).width(GameConstants.wToRelative(320)).height(GameConstants.wToRelative(55))
                    .pad(GameConstants.hToRelative(16));
            table.row();
        }
        table.add(backBtn).width(GameConstants.wToRelative(250)).height(GameConstants.wToRelative(55))
                .pad(GameConstants.hToRelative(16));
        table.setVisible(true);
    }

    public void hide() {
        table.setVisible(false);
        raceImage.setVisible(false);
        raceSymbol.setVisible(false);
        raceDescriptionTable.setVisible(false);
        backBtn.setVisible(false);
        contBtn.setVisible(false);
    }

    @Override
    public void dispose() {
        DynamicTextureManager.unregister(labelTex);
        labelBackground.dispose();
    }
}
