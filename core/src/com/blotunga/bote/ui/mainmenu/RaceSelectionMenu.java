/*
 * Copyright (C) 2014-2016 Blotunga
 *
 * This file is part of the Birth of the Empires project.
 *
 * Licensed under Mozilla Public License, v. 2.0. (the "License").
 * You may not use this file except in compliance with
 * the License. You may obtain a copy of the License at:
 *
 * http://mozilla.org/MPL/2.0/
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.blotunga.bote.ui.mainmenu;

import java.util.zip.InflaterInputStream;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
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
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.SndMgrValue;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.network.BotEClient.ClientState;
import com.blotunga.bote.network.BotEClient;
import com.blotunga.bote.network.NetworkHandler;
import com.blotunga.bote.network.NetworkPlayer;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ui.screens.MainMenu;
import com.esotericsoftware.kryo.io.Input;

public class RaceSelectionMenu implements Disposable, NetworkHandler {
    private ScreenManager manager;
    private Skin skin;
    private Image raceImage;
    private Image raceSymbol;
    private Table table;
    private TextButton backBtn;
    private TextButton contBtn;
    private Table raceDescriptionTable;
    private Stage stage;

    public RaceSelectionMenu(final ScreenManager manager, Stage stage, Skin skin) {
        this.manager = manager;
        this.skin = skin;
        this.stage = stage;

        table = new Table();
        Rectangle rect = GameConstants.coordsToRelative(30, 650, 275, 600);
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

        SpriteDrawable dr = manager.getScreen().getTintedDrawable(GameConstants.UI_BG_SIMPLE, new Color(0.1f, 0.1f, 0.1f, 0.5f));

        raceDescriptionTable = new Table();
        raceDescriptionTable.setBackground(dr);
        raceDescriptionTable.setBounds(rect.x, rect.y, rect.width, rect.height);
        raceDescriptionTable.setVisible(false);

        stage.addActor(raceImage);
        stage.addActor(raceSymbol);
        stage.addActor(raceDescriptionTable);

        backBtn = new TextButton(StringDB.getString("BTN_BACK", true), skin);
        backBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                if (!manager.getMultiPlayerManager().isMultiPlayer())
                    ((MainMenu) manager.getScreen()).showMainMenu();
                else
                    ((MainMenu) manager.getScreen()).showMultiplayerMenu();
            }
        });

        rect = GameConstants.coordsToRelative(425, 240, 250, 55);
        contBtn = new TextButton(StringDB.getString("BTN_NEXT", true), skin);
        contBtn.setBounds(rect.x, rect.y, rect.width, rect.height);
        contBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                if (manager.getMultiPlayerManager().isMultiPlayer() && manager.getMultiPlayerManager().isServer())
                    manager.getMultiPlayerManager().getServer().setupGame();
                ((MainMenu) manager.getScreen()).showInitialSettingsMenu();
            }
        });
        contBtn.setVisible(false);
        stage.addActor(contBtn);
    }

    public void show() {
        backBtn.setVisible(true);
        table.clear();
        if (manager.getMultiPlayerManager().isMultiPlayer()) {
            BotEClient client = manager.getMultiPlayerManager().getClient();
            if (client == null)
                client = manager.getMultiPlayerManager().connectClient(manager.getMultiPlayerManager().isServer() ? "127.0.0.1" : "");
            client.addListener(this);
        }

        ActorGestureListener listener = new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                TextButton btn = (TextButton) event.getListenerActor();
                String selectedRace = (String) event.getListenerActor().getUserObject();
                String old = manager.getRaceController().getPlayerRaceString();
                if (manager.getMultiPlayerManager().isMultiPlayer())
                    if (manager.getMultiPlayerManager().getClient().getState() == ClientState.ClientStateWaitForData)
                        return;
                if (manager.getMultiPlayerManager().isMultiPlayer() && !selectedRace.equals(old))
                    if (manager.getMultiPlayerManager().isSelected(selectedRace))
                        return;

                if (!btn.isDisabled()) {
                    btn.setDisabled(true);
                    skin.setEnabled(btn, false);
                    manager.getRaceController().setPlayerRace(selectedRace);
                    Major race = manager.getRaceController().getPlayerRace();
                    raceImage.setVisible(true);
                    String path = "graphics/races/" + race.getGraphicFileName() + ".jpg";
                    raceImage.setDrawable(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate(path))));
                    raceSymbol.setDrawable(new TextureRegionDrawable(manager.getSymbolTextures(race.getRaceId())));
                    manager.getSoundManager().playSound(SndMgrValue.SNDMGR_MSG_RACESELECT, race.getPrefix());
                    if (!manager.getMultiPlayerManager().isMultiPlayer() || manager.getMultiPlayerManager().getServer() != null)
                        contBtn.setVisible(true);

                    raceDescriptionTable.clear();
                    float vPad = GameConstants.hToRelative(10);
                    float hPad = GameConstants.wToRelative(10);
                    LabelStyle lstyle = new Label.LabelStyle();
                    lstyle.font = manager.getScaledFont();
                    Label raceDescription = new Label(race.getDescription(), lstyle);
                    raceDescription.setWrap(true);
                    raceSymbol.setVisible(true);
                    raceDescriptionTable.add(raceDescription).space(vPad, hPad, vPad, hPad)
                            .width(raceDescriptionTable.getWidth() - hPad * 2);
                    raceDescriptionTable.setVisible(true);
                    if (manager.getMultiPlayerManager().isMultiPlayer()) {
                        Label l = table.findActor(selectedRace + "_LABEL");
                        l.setVisible(true);
                        l.setText(manager.getGameSettings().userName);
                    }
                } else if (manager.getRaceController().getPlayerRaceString().equals(btn.getName())) {
                    btn.setDisabled(false);
                    skin.setEnabled(btn, true);
                    raceImage.setVisible(false);
                    raceDescriptionTable.setVisible(false);
                    raceSymbol.setVisible(false);
                    contBtn.setVisible(false);
                    table.findActor(selectedRace + "_LABEL").setVisible(false);
                    selectedRace = "";
                    manager.getRaceController().setPlayerRace(selectedRace);
                }

                if (manager.getMultiPlayerManager().isMultiPlayer())
                    manager.getMultiPlayerManager().getClient().requestRace(selectedRace);

                TextButton tb = table.findActor(old);
                if (tb != null && tb.isDisabled() && !selectedRace.equals(old)) { // player race is initialized to MAJOR1 so it can happen
                    tb.setDisabled(false);
                    skin.setEnabled(tb, true);
                    table.findActor(old + "_LABEL").setVisible(false);
                }
            }
        };

        Drawable dr = manager.getScreen().getTintedDrawable(GameConstants.UI_BG_SIMPLE, new Color(0, 0, 0, 0.75f));
        dr.setMinHeight(manager.getScaledFont().getLineHeight());
        float buttonWidth = GameConstants.wToRelative(340);
        float pad = GameConstants.hToRelative(32);

        for (int i = 0; i < manager.getRaceController().getMajors().size; i++) {
            Major race = manager.getRaceController().getMajors().getValueAt(i);
            LabelStyle ls = new LabelStyle(manager.getScaledFont(), Color.GREEN);
            ls.background = dr;
            Label userLabel = new Label("", ls);
            userLabel.setAlignment(Align.center);
            userLabel.setVisible(false);
            userLabel.setName(race.getRaceId() + "_LABEL");
            table.add(userLabel).width(buttonWidth).height(pad);
            table.row();
            TextButton rb = new TextButton(race.getEmpireName(), skin);
            rb.setName(race.getRaceId());
            rb.setUserObject(race.getRaceId());
            rb.align(Align.left);
            rb.addListener(listener);
            table.add(rb).width(buttonWidth).height(GameConstants.wToRelative(55));
            table.row();
        }
        table.add(backBtn).width(GameConstants.wToRelative(250)).height(GameConstants.wToRelative(55)).spaceTop(pad);
        table.setVisible(true);
    }

    public void hide() {
        if (raceImage.isVisible()) {
            String path = "graphics/races/" + manager.getRaceController().getPlayerRace().getGraphicFileName() + ".jpg";
            if (manager.getAssetManager().isLoaded(path))
                manager.getAssetManager().unload(path);
        }
        if (manager.getMultiPlayerManager().getClient() != null) {
            manager.getMultiPlayerManager().getClient().removeListener(this);
        }
        table.setVisible(false);
        raceImage.setVisible(false);
        raceSymbol.setVisible(false);
        raceDescriptionTable.setVisible(false);
        backBtn.setVisible(false);
        contBtn.setVisible(false);
    }

    @Override
    public void onClientChangedRaces() {
        final ArrayMap<String, NetworkPlayer> players = manager.getMultiPlayerManager().getPlayers();
        if (players == null)
            return;

        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < players.size; i++) {
                    String id = players.getKeyAt(i);
                    TextButton btn = table.findActor(id);
                    boolean isInUse = players.getValueAt(i).isInUse();
                    btn.setDisabled(isInUse);
                    skin.setEnabled(btn, !isInUse);
                    Label l = table.findActor(id + "_LABEL");
                    l.setText(players.getValueAt(i).getUser());
                    l.setVisible(isInUse);
                    stage.draw();
                }
            }
        });
    }

    @Override
    public void onClientWaitSetup() {
        final ArrayMap<String, NetworkPlayer> players = manager.getMultiPlayerManager().getPlayers();
        if (players == null)
            return;

        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < players.size; i++) {
                    String id = players.getKeyAt(i);
                    TextButton btn = table.findActor(id);
                    btn.setDisabled(true);
                    skin.setEnabled(btn, false);
                }
                backBtn.setVisible(false);
                stage.draw();
            }
        });
    }

    @Override
    public void onClientBeginGame() {
        BotEClient client = manager.getMultiPlayerManager().getClient();
        Input in = new Input(new InflaterInputStream(client.getStream()));
        manager.readBeginGameData(manager.getKryo(), in); //TODO: check return value
    }

    @Override
    public void onStartGame() {
        BotEClient client = manager.getMultiPlayerManager().getClient();
        final Input in = new Input(new InflaterInputStream(client.getStream()));
        manager.createUniverse();
        manager.getUniverseMap().readNextRoundData(manager.getKryo(), in);
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                manager.setView(ViewTypes.LOADING_SCREEN, true);
            }
        });
    }

    @Override
    public void onNextRound() {
    }

    @Override
    public void dispose() {
    }

}
