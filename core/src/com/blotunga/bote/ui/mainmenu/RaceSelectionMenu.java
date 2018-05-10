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

import java.io.ByteArrayInputStream;
import java.util.zip.InflaterInputStream;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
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
    private ScrollPane selectScroller;
    private boolean receivedRaces;
    private boolean visible;

    public RaceSelectionMenu(final ScreenManager manager, Stage stage, Skin skin) {
        this.manager = manager;
        this.skin = skin;
        this.stage = stage;

        table = new Table();
        Rectangle rect = GameConstants.coordsToRelative(30, 650, 340, 540);
        table.setBounds(rect.x, rect.y, rect.width, rect.height);
        table.align(Align.topLeft);
        selectScroller = new ScrollPane(table, skin);
        selectScroller.setVariableSizeKnobs(false);
        selectScroller.setScrollingDisabled(true, false);
        selectScroller.setBounds(rect.x, rect.y, rect.width, rect.height);
        stage.addActor(selectScroller);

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
        rect = GameConstants.coordsToRelative(30, 95, 340, 55);
        backBtn.setBounds(rect.x, rect.y, rect.width, rect.height);
        backBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                manager.getRaceController().reInit();
                if (!manager.getMultiPlayerManager().isMultiPlayer() || manager.getMultiPlayerManager().isServer()) {
                    manager.getRaceController().reInit();
                    manager.getMultiPlayerManager().stop();
                    manager.getGamePreferences().gameLoaded = "";
                    ((MainMenu) manager.getScreen()).showNewOrLoadMenu();
                } else
                    ((MainMenu) manager.getScreen()).showMultiplayerMenu();
            }
        });
        stage.addActor(backBtn);

        rect = GameConstants.coordsToRelative(425, 240, 250, 55);
        contBtn = new TextButton(StringDB.getString("BTN_NEXT", true), skin);
        contBtn.setBounds(rect.x, rect.y, rect.width, rect.height);
        contBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                contBtn.setVisible(false);
                if (manager.isGameLoaded()) {
                    //send start data to all clients
                    if (manager.getMultiPlayerManager().isServer()) {
                        manager.getMultiPlayerManager().getServer().setupGame();
                        manager.getMultiPlayerManager().getServer().beginGame();
                        manager.getMultiPlayerManager().getServer().startGame();
                    }
                    if (!manager.getMultiPlayerManager().isMultiPlayer())
                        manager.setView(ViewTypes.LOADING_SCREEN, true);
                } else {
                    ((MainMenu) manager.getScreen()).showInitialSettingsMenu();
                    if (manager.getMultiPlayerManager().isServer())
                        manager.getMultiPlayerManager().getServer().setupGame();
                }
            }
        });
        contBtn.setVisible(false);
        stage.addActor(contBtn);
        receivedRaces = false;
        visible = false;
    }

    public void show() {
        visible = true;
        backBtn.setVisible(true);
        if (manager.getMultiPlayerManager().isMultiPlayer()) {
            if (manager.getMultiPlayerManager().isServer())
                manager.getMultiPlayerManager().getServer().listen();

            BotEClient client = manager.getMultiPlayerManager().getClient();
            if(client.getState() == ClientState.ClientStateDisconnected) {
                if (manager.getMultiPlayerManager().isServer())
                   manager.getMultiPlayerManager().connectClient("127.0.0.1");
                else
                   manager.getMultiPlayerManager().connectClient("");
            }
            client.addListener(this);
            client.updateConnection();
        } else {
            drawRaceButtons();
        }
    }

    private void drawRaceButtons() {
        table.clear();
        ActorGestureListener listener = new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                TextButton btn = (TextButton) event.getListenerActor();
                if (button == 0 && !btn.isDisabled()) {
                    String selectedRace = (String) event.getListenerActor().getUserObject();
                    String old = manager.getRaceController().getPlayerRaceString();
                    if (manager.getMultiPlayerManager().isMultiPlayer())
                        if (manager.getMultiPlayerManager().getClient().getState() == ClientState.ClientStateWaitForData)
                            return;
                    if (manager.getMultiPlayerManager().isMultiPlayer() && !selectedRace.equals(old))
                        if (manager.getMultiPlayerManager().isSelected(selectedRace)) {
                            btn.setChecked(true);
                            return;
                        }

                    if (btn.isChecked()) {
                        manager.getRaceController().setPlayerRace(selectedRace);
                        Major race = manager.getRaceController().getPlayerRace();
                        raceImage.setVisible(true);
                        String path = "graphics/races/" + race.getGraphicFileName() + ".jpg";
                        raceImage.setDrawable(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate(path))));
                        raceSymbol.setDrawable(new TextureRegionDrawable(manager.getSymbolTextures(race.getRaceId())));
                        manager.getSoundManager().playSound(SndMgrValue.SNDMGR_MSG_RACESELECT, race.getPrefix());
                        if (!manager.getMultiPlayerManager().isMultiPlayer() || manager.getMultiPlayerManager().isServer())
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
                    if (tb != null && tb.isChecked() && !selectedRace.equals(old)) { // player race is initialized to MAJOR1 so it can happen
                        tb.toggle();
                        table.findActor(old + "_LABEL").setVisible(false);
                    }
                } else if (button == 1 && (!manager.getMultiPlayerManager().isMultiPlayer() || manager.getMultiPlayerManager().isMultiPlayer() && manager.getMultiPlayerManager().isServer()) && manager.getGamePreferences().gameLoaded.isEmpty()) {
                    disableRace(btn, !btn.isDisabled());
                    manager.getMultiPlayerManager().getServer().sendChosenRaces();
                }
            }

            @Override
            public boolean longPress (Actor actor, float x, float y) {
                TextButton btn = (TextButton) actor;
                if (!manager.getMultiPlayerManager().isMultiPlayer() || manager.getMultiPlayerManager().isMultiPlayer() && manager.getMultiPlayerManager().isServer())
                    disableRace(btn, !btn.isDisabled());
                return false;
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
            TextButtonStyle style = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
            style.checkedFontColor = Color.BLACK;
            style.disabledFontColor = Color.RED;
            TextButton rb = new TextButton(race.getEmpireName(), style);
            rb.setName(race.getRaceId());
            rb.setUserObject(race.getRaceId());
            rb.align(Align.left);
            rb.addListener(listener);
            table.add(rb).width(buttonWidth).height(GameConstants.wToRelative(55));
            table.row();
        }

        table.setVisible(true);
        selectScroller.setVisible(true);
    }

    private void disableRace(TextButton btn, boolean disable) {
        btn.setDisabled(disable);
        skin.setEnabled(btn, !disable);
        String id = (String) btn.getUserObject();
        manager.getRaceController().getMajors().get(id).setDisabled(disable);
        if (manager.getRaceController().getPlayerRaceString().equals(id)) {
            raceImage.setVisible(false);
            raceDescriptionTable.setVisible(false);
            raceSymbol.setVisible(false);
            contBtn.setVisible(false);
            btn.setChecked(false);
            table.findActor(id + "_LABEL").setVisible(false);
            manager.getRaceController().setPlayerRace("");
        }
    }

    public void hide() {
        visible = false;
        receivedRaces = false;
        if (raceImage.isVisible()) {
            String path = "graphics/races/" + manager.getRaceController().getPlayerRace().getGraphicFileName() + ".jpg";
            if (manager.getAssetManager().isLoaded(path))
                manager.getAssetManager().unload(path);
        }
        manager.getMultiPlayerManager().getClient().removeListener(this);
        table.setVisible(false);
        raceImage.setVisible(false);
        raceSymbol.setVisible(false);
        raceDescriptionTable.setVisible(false);
        backBtn.setVisible(false);
        contBtn.setVisible(false);
        selectScroller.setVisible(false);
    }

    @Override
    public void onClientChangedRaces(BotEClient client) {
        final ArrayMap<String, NetworkPlayer> players = manager.getMultiPlayerManager().getPlayers();
        if (players == null || !visible)
            return;

        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                if (!receivedRaces) {
                    for (int i = 0; i < manager.getRaceController().getMajors().size; i++) {
                        String id = manager.getRaceController().getMajors().getKeyAt(i);
                        if (players.get(id) == null) {
                            manager.getRaceController().removeRace(id);
                            i--;
                        }
                    }
                    drawRaceButtons();
                    receivedRaces = true;
                }

                for (int i = 0; i < players.size; i++) {
                    String id = players.getKeyAt(i);
                    TextButton btn = table.findActor(id);
                    boolean isInUse = players.getValueAt(i).isInUse();
                    btn.setChecked(isInUse);
                    boolean isDisabled = players.getValueAt(i).isDisabled();
                    btn.setDisabled(isDisabled);
                    skin.setEnabled(btn, !isDisabled);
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
    public void onClientBeginGame(ByteArrayInputStream stream) {
        Input in = new Input(new InflaterInputStream(stream));
        manager.readBeginGameData(manager.getKryo(), in); //TODO: check return value
    }

    @Override
    public void onStartGame(ByteArrayInputStream stream) {
        Input in = new Input(new InflaterInputStream(stream));
        if (!manager.getMultiPlayerManager().isServer())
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
    public void onNextRound(ByteArrayInputStream stream) {
    }

    @Override
    public void dispose() {
    }

    @Override
    public void onClientDisconnected(BotEClient client) {
    }

}
