package com.blotunga.bote.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.SndMgrValue;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ui.optionsview.LoadSaveWidget;
import com.blotunga.bote.ui.optionsview.OptionsButtonType;
import com.blotunga.bote.utils.PercentageWidget;
import com.blotunga.bote.utils.ValueChangedEvent;

public class OptionsScreen extends ZoomableScreen implements ValueChangedEvent {
    private Table nameTable;
    private LoadSaveWidget saveLoadWidget;
    private Table soundTable;
    private TextureRegion lineDrawable;
    private Color normalColor;

    public OptionsScreen(final ScreenManager screenManager) {
        super(screenManager, "top5menu", "");
        float xOffset = sidebarLeft.getPosition().width;
        Major playerRace = screenManager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        lineDrawable = new TextureRegion(game.getAssetManager().get("graphics/ui/line.png", Texture.class));

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(200, 790, 800, 40);
        nameTable.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        mainStage.addActor(nameTable);
        String s = StringDB.getString("BTN_OPTIONS");
        nameTable.add(s, "hugeFont", normalColor);
        nameTable.setVisible(false);

        saveLoadWidget = new LoadSaveWidget(screenManager, mainStage, skin, xOffset, 0,
                playerRace.getRaceDesign().clrNormalText, playerRace.getRaceDesign().clrListMarkTextColor);

        rect = GameConstants.coordsToRelative(230, 650, 870, 500);
        soundTable = new Table();
        mainStage.addActor(soundTable);
        soundTable.setBounds((int) (rect.x + xOffset), rect.y, rect.width, rect.height);
        soundTable.align(Align.top);
        soundTable.setVisible(false);

        for (int i = 0; i < OptionsButtonType.values().length; i++) {
            OptionsButtonType type = OptionsButtonType.values()[i];
            rect = GameConstants.coordsToRelative(55, 650 - i * 45, 160, 40);
            String text = "";
            if (type == OptionsButtonType.GRID)
                text = screenManager.getGameSettings().drawGrid ? StringDB.getString("DISABLE") : StringDB
                        .getString("ENABLE");
            if (type == OptionsButtonType.NAMES)
                text = screenManager.getGameSettings().showStarSystemNames ? StringDB.getString("DISABLE") : StringDB
                        .getString("ENABLE");
            if (type == OptionsButtonType.ROUTES)
                text = screenManager.getGameSettings().drawRoutes ? StringDB.getString("DISABLE") : StringDB
                        .getString("ENABLE");
            if (type == OptionsButtonType.AUTOSAVE)
                text = screenManager.getGameSettings().autoSave ? StringDB.getString("DISABLE") : StringDB
                        .getString("ENABLE");
            if (type == OptionsButtonType.PRELOAD)
                text = screenManager.getGameSettings().isLowMemProfile() ? StringDB.getString("ENABLE") : StringDB
                        .getString("DISABLE");
            text = StringDB.getString(type.getLabel(), true, text);
            TextButton button = new TextButton(text, sidebarLeft.getSkin(), "default");
            button.setUserObject(type);
            button.setBounds((int) (rect.x + xOffset), rect.y, rect.width, rect.height);
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    TextButton b = (TextButton) event.getListenerActor();
                    OptionsButtonType bt = (OptionsButtonType) event.getListenerActor().getUserObject();
                    String text = "";
                    switch (bt) {
                        case GRID:
                            game.getGameSettings().drawGrid = !game.getGameSettings().drawGrid;
                            text = game.getGameSettings().drawGrid ? StringDB.getString("DISABLE") : StringDB
                                    .getString("ENABLE");
                            break;
                        case NAMES:
                            game.getGameSettings().showStarSystemNames = !game.getGameSettings().showStarSystemNames;
                            text = game.getGameSettings().showStarSystemNames ? StringDB.getString("DISABLE")
                                    : StringDB.getString("ENABLE");
                            break;
                        case ROUTES:
                            game.getGameSettings().drawRoutes = !game.getGameSettings().drawRoutes;
                            text = game.getGameSettings().drawRoutes ? StringDB.getString("DISABLE") : StringDB
                                    .getString("ENABLE");
                            break;
                        case PRELOAD:
                            if (game.getGameSettings().isLowMemProfile())
                                game.getGameSettings().setHighMemProfile();
                            else
                                game.getGameSettings().setLowMemProfile();
                            text = game.getGameSettings().isLowMemProfile() ? StringDB.getString("ENABLE") : "Disable ";
                            break;
                        case AUTOSAVE:
                            game.getGameSettings().autoSave = !game.getGameSettings().autoSave;
                            text = game.getGameSettings().autoSave ? StringDB.getString("DISABLE") : StringDB
                                    .getString("ENABLE");
                            break;
                        case EXIT:
                            Gdx.app.exit();
                            break;
                        default:
                            hide();
                            show(bt);
                            break;
                    }
                    text = StringDB.getString(bt.getLabel(), true, text);
                    b.setText(text);
                }
            });
            mainStage.addActor(button);
        }
    }

    @Override
    public void show() {
        show(null);
    }

    public void show(OptionsButtonType type) {
        super.hide();
        super.show();
        nameTable.setVisible(true);
        if (type != null) {
            switch (type) {
                case SOUND:
                    showSoundSettings();
                    break;
                case SAVE:
                    saveLoadWidget.show(true);
                    break;
                case LOAD:
                    saveLoadWidget.show(false);
                    break;
                default:
                    break;
            }
        }
    }

    private void showSoundSettings() {
        soundTable.clear();
        float widgetHeight = GameConstants.hToRelative(25);
        float widgetPad = GameConstants.wToRelative(3);
        float widgetWidth = GameConstants.wToRelative(12);
        Label label = new Label(StringDB.getString("MUSIC_VOLUME") + "("
                + (int) (game.getGameSettings().musicVolume * 100) + "%)", skin, "normalFont", normalColor);
        soundTable.add(label);
        soundTable.row();
        PercentageWidget musicWidget = new PercentageWidget(0, skin, widgetWidth, widgetHeight, widgetPad, 50, 0, 100,
                (int) (game.getGameSettings().musicVolume * 100), lineDrawable, this);
        soundTable.add(musicWidget.getWidget());
        soundTable.row();
        label = new Label(StringDB.getString("SOUND_VOLUME") + "(" + (int) (game.getGameSettings().effectsVolume * 100)
                + "%)", skin, "normalFont", normalColor);
        soundTable.add(label);
        soundTable.row();
        PercentageWidget soundWidget = new PercentageWidget(1, skin, widgetWidth, widgetHeight, widgetPad, 50, 0, 100,
                (int) (game.getGameSettings().effectsVolume * 100), lineDrawable, this);
        soundTable.add(soundWidget.getWidget());
        soundTable.setVisible(true);
    }

    @Override
    public void hide() {
        saveLoadWidget.hide();
        nameTable.setVisible(false);
        soundTable.setVisible(false);
    }

    @Override
    public void valueChanged(int typeID, int value) {
        if (typeID == 0) {
            game.getGameSettings().musicVolume = value / 100.0f;
            game.getMusic().setVolume(game.getGameSettings().musicVolume);
        } else if (typeID == 1) {
            game.getGameSettings().effectsVolume = value / 100.0f;
            game.getSoundManager().playSound(SndMgrValue.SNDMGR_SOUND_SHIPTARGET);
        }
        show(OptionsButtonType.SOUND);
    }
}
