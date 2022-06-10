/*
 * Copyright (C) 2014-2017 Blotunga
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
import java.net.InetAddress;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldFilter;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldListener;
import com.badlogic.gdx.scenes.scene2d.ui.TextTooltip;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextTooltip.TextTooltipStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectSet;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.network.BotEClient;
import com.blotunga.bote.network.NetworkHandler;
import com.blotunga.bote.ui.screens.MainMenu;
import com.blotunga.bote.utils.ui.LongPressTextTooltip;
import com.blotunga.bote.utils.ui.TextFieldWithPopup;

public class MultiplayerMenu  implements Disposable, NetworkHandler {
    private enum MenuState {
        SHOW_OPTION,
        HOST_GAME,
        JOIN_GAME,
    }

    enum MultiplayerMenuButtonType {
        BTN_HOST("CREATEGAME", "CREATEGAMETT", MenuState.HOST_GAME),
        BTN_CLIENT("JOINGAME", "JOINGAMETT", MenuState.JOIN_GAME);

        private String name;
        private String tooltip;
        private MenuState newState;

        MultiplayerMenuButtonType(String name, String tooltip, MenuState newState) {
            this.name = name;
            this.tooltip = tooltip;
            this.newState = newState;
        }

        public String getName() {
            return name;
        }

        public String getTooltip() {
            return tooltip;
        }

        public MenuState getNewState() {
            return newState;
        }
    }

    private ScreenManager manager;
    private Skin skin;
    private TextButton contBtn;
    private TextButton backBtn;
    private Table uiTable;
    private volatile MenuState state;
    private volatile boolean visible;
    private float buttonWidth = GameConstants.wToRelative(250);
    private float buttonHeight = GameConstants.hToRelative(50);
    private float buttonPad = GameConstants.hToRelative(30);
    private ObjectSet<String> triedAddresses;
    private ObjectSet<BotEClient> foundClients;

    public MultiplayerMenu(ScreenManager screenManager, Stage stage, Skin skin) {
        manager = screenManager;
        this.skin = skin;

        uiTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(30, 650, 1380, 600);
        uiTable.setBounds(rect.x, rect.y, rect.width, rect.height);
        uiTable.align(Align.topLeft);
        stage.addActor(uiTable);

        backBtn = new TextButton(StringDB.getString("BTN_BACK", true), skin);
        backBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                manager.getMultiPlayerManager().clearServer();
                manager.getMultiPlayerManager().stop();
                switch (state) {
                    case HOST_GAME:
                    case JOIN_GAME:
                        state = MenuState.SHOW_OPTION;
                        show();
                        break;
                    default:
                        ((MainMenu) manager.getScreen()).showMainMenu();
                        break;
                }
            }
        });

        contBtn = new TextButton(StringDB.getString("BTN_NEXT", true), skin);
        contBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                BotEClient client = manager.getMultiPlayerManager().getClient();
                client.disconnect();
                manager.getGameSettings().userName = ((TextField) uiTable.findActor("USER_NAME")).getText();
                manager.getGameSettings().tcpIpPort = Integer.parseInt(((TextField) uiTable.findActor("SERVER_PORT")).getText());
                TextField tf = (TextField) uiTable.findActor("SERVER_IP");
                if (state == MenuState.HOST_GAME) {
                    manager.getMultiPlayerManager().setServer();
                    ((MainMenu) manager.getScreen()).showNewOrLoadMenu();
                } else {
                    manager.getGameSettings().lastUsedIP = tf.getText();
                    ((MainMenu) manager.getScreen()).showRaceSelection();
                }
            }
        });

        state = MenuState.SHOW_OPTION;
        triedAddresses = new ObjectSet<String>();
        foundClients = new ObjectSet<BotEClient>();
    }

    public void show() {
        triedAddresses.clear();
        foundClients.clear();
        manager.getMultiPlayerManager().stop();
        manager.setSaveSeed(true);
        uiTable.clear();
        Table table = new Table();
        if (state == MenuState.SHOW_OPTION)
            showMultiplayerSelectMenu(table);
        else if (state == MenuState.HOST_GAME)
            showHostOrJoinGameMenu(table, true);
        else if (state == MenuState.JOIN_GAME)
            showHostOrJoinGameMenu(table, false);
        uiTable.add(table).height(uiTable.getHeight() - buttonHeight).width(uiTable.getWidth());
        uiTable.row();
        table = new Table();
        table.add(backBtn).width(buttonWidth).height(buttonHeight);
        if (state != MenuState.SHOW_OPTION)
            table.add(contBtn).width(buttonWidth).height(buttonHeight).spaceLeft(buttonPad);
        uiTable.add(table);
        uiTable.setVisible(true);
        visible = true;
        Thread th = new Thread() {
            @Override
            public void run() {
                BotEClient client = manager.getMultiPlayerManager().getClient();
                while (visible && state == MenuState.JOIN_GAME) {
                    synchronized(MultiplayerMenu.this) {
                        List<InetAddress> addresses = client.getServers();
                        for(InetAddress addr : addresses) {
                            if (!triedAddresses.contains(addr.getHostAddress())) {
                                BotEClient pollClient = new BotEClient(manager);
                                manager.getMultiPlayerManager().pollClients().add(pollClient);
                                pollClient.addListener(MultiplayerMenu.this);
                                pollClient.connect(addr.getHostAddress());
                                triedAddresses.add(addr.getHostAddress());
                            }
                        }
                    }
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                    }
                }
            }
        };
        th.start();

    }

    private void clearHostScroller(Table table) {
        table.clear();
        Label l = new Label(StringDB.getString("FOUND_BOTE_SERVERS", true), skin);
        l.setColor(Color.YELLOW);
        l.setAlignment(Align.center);
        table.add(l).spaceRight(GameConstants.wToRelative(10)).spaceBottom(GameConstants.hToRelative(10)).width(GameConstants.wToRelative(240)).align(Align.center);
        l = new Label(StringDB.getString("LANSERVERNAME"), skin);
        l.setColor(Color.YELLOW);
        l.setAlignment(Align.center);
        table.add(l).spaceRight(GameConstants.wToRelative(10)).spaceBottom(GameConstants.hToRelative(10)).width(GameConstants.wToRelative(240)).align(Align.center);
        l = new Label(StringDB.getString("NUMBER_OF_PLAYERS"), skin);
        l.setColor(Color.YELLOW);
        l.setAlignment(Align.center);
        table.add(l).spaceRight(GameConstants.wToRelative(10)).spaceBottom(GameConstants.hToRelative(10)).width(GameConstants.wToRelative(200)).align(Align.center);
        table.row();
    }

    private void showHostOrJoinGameMenu(Table table, boolean server) {
        Table container = new Table();
        Drawable dr = manager.getScreen().getTintedDrawable(GameConstants.UI_BG_SIMPLE, new Color(0, 0, 0, 0.75f));
        container.setBackground(dr);
        if (!server) {
            ScrollPane pane = new ScrollPane(container);
            pane.setScrollingDisabled(true, false);
            container.setName("HOSTSCROLLER");
            container.align(Align.top);
            table.add(pane).width(GameConstants.wToRelative(720)).height(GameConstants.hToRelative(240)).spaceBottom(GameConstants.hToRelative(20));
            clearHostScroller(container);

            table.row();
            container = new Table();
            container.setBackground(dr);
        }

        //Host, port etc
        Label l = new Label(StringDB.getString("PLAYERNAME"), skin);
        container.add(l).spaceRight(GameConstants.wToRelative(10)).spaceBottom(GameConstants.hToRelative(10)).align(Align.right);
        Texture tex = (Texture) manager.getAssetManager().get(GameConstants.UI_BG_ROUNDED);
        Color fontColor = new Color(Color.WHITE);
        TextFieldWithPopup tf = new TextFieldWithPopup(manager.getGameSettings().userName, skin, tex, fontColor);
        tf.setName("USER_NAME");
        tf.setPopupTimeOut(4.0f);
        container.add(tf).spaceBottom(GameConstants.hToRelative(10));
        container.row();
        if (!server) {
            l = new Label(StringDB.getString("SERVERIP"), skin);
            container.add(l).spaceRight(GameConstants.wToRelative(10)).spaceBottom(GameConstants.hToRelative(10)).align(Align.right);
            tf = new TextFieldWithPopup(manager.getGameSettings().lastUsedIP, skin, tex, fontColor);
            tf.setName("SERVER_IP");
            tf.setPopupTimeOut(4.0f);
            container.add(tf).spaceBottom(GameConstants.hToRelative(10));
            container.row();
        }
        l = new Label(StringDB.getString("PORT"), skin);
        container.add(l).spaceRight(GameConstants.wToRelative(10)).spaceBottom(GameConstants.hToRelative(10)).align(Align.right);
        tf = new TextFieldWithPopup(manager.getGameSettings().tcpIpPort + "", skin, tex, fontColor);
        tf.setName("SERVER_PORT");
        tf.setPopupTimeOut(4.0f);
        tf.setMaxLength(5);
        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
        tf.setTextFieldListener(new TextFieldListener() {
            @Override
            public void keyTyped(TextField textField, char c) {
                if (!textField.getText().isEmpty()) {
                    int port = Integer.parseInt(textField.getText());
                    int maxPort = (1 << 16) - 1;
                    if (port > maxPort)
                        textField.setText(maxPort + "");
                }
            }
        });
        container.add(tf).spaceBottom(GameConstants.hToRelative(10));
        container.row();
        table.add(container).width(GameConstants.wToRelative(480)).height(GameConstants.hToRelative(240));
    }

    private void showMultiplayerSelectMenu(Table table) {
        Drawable dr = manager.getScreen().getTintedDrawable(GameConstants.UI_BG_SIMPLE, Color.DARK_GRAY);
        dr.setMinHeight(manager.getScaledFont().getLineHeight());
        for (int i = 0; i < MultiplayerMenuButtonType.values().length; i++) {
            MultiplayerMenuButtonType bt = MultiplayerMenuButtonType.values()[i];
            TextButton tb = new TextButton(StringDB.getString(bt.getName()), skin);
            tb.setName(bt.getName());
            tb.setUserObject(bt.getNewState());
            LabelStyle ls = new LabelStyle(manager.getScaledFont(), Color.WHITE);
            TextTooltipStyle style = new TextTooltipStyle(ls, dr);
            if(Gdx.app.getType() == ApplicationType.Android) {
                LongPressTextTooltip tp = new LongPressTextTooltip(StringDB.getString(bt.getTooltip()), style);
                tp.setInstant(true);
                tb.addListener(tp.getListener());
            } else {
                TextTooltip tp = new TextTooltip(StringDB.getString(bt.getTooltip()), style);
                tb.addListener(tp);
            }

            tb.addListener(new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    MenuState newState = (MenuState) event.getListenerActor().getUserObject();
                    state = newState;
                    show();
                }
            });
            table.add(tb).width(buttonWidth).height(buttonHeight).spaceBottom(buttonPad);
            table.row();
        }
    }

    public void hide() {
        visible = false;
        manager.setSaveSeed(false);
        uiTable.setVisible(false);
        manager.getMultiPlayerManager().getClient().removeListener(this);
        triedAddresses.clear();
        for (BotEClient c : foundClients)
            c.dispose();
        foundClients.clear();
        if (state == MenuState.JOIN_GAME)
            clearHostScroller((Table) uiTable.findActor("HOSTSCROLLER"));
    }

    @Override
    public void dispose() {
    }

    @Override
    public void onClientWaitSetup() {
    }

    @Override
    public void onClientChangedRaces(BotEClient client) {
        if (!foundClients.contains(client)) {
            foundClients.add(client);
            EventListener listener = new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    TextField tf = (TextField) uiTable.findActor("SERVER_IP");
                    tf.setText((String) event.getListenerActor().getUserObject());
                    if (count > 1) {
                        manager.getGameSettings().userName = ((TextField) uiTable.findActor("USER_NAME")).getText();
                        manager.getGameSettings().tcpIpPort = Integer.parseInt(((TextField) uiTable.findActor("SERVER_PORT")).getText());
                        manager.getGameSettings().lastUsedIP = tf.getText();
                        ((MainMenu) manager.getScreen()).showRaceSelection();
                    }
                }
            };

            Table table = uiTable.findActor("HOSTSCROLLER");
            if (table != null) {
                Label l = new Label(client.getHostAddress(), skin);
                l.setUserObject(client.getHostAddress());
                l.addListener(listener);
                table.add(l).spaceRight(GameConstants.wToRelative(10)).spaceBottom(GameConstants.hToRelative(10)).align(Align.center);
                l = new Label(client.getHostUser(), skin);
                l.setUserObject(client.getHostAddress());
                l.addListener(listener);
                table.add(l).spaceRight(GameConstants.wToRelative(10)).spaceBottom(GameConstants.hToRelative(10)).align(Align.center);
                l = new Label(client.getPlayerSlots().toString(), skin);
                l.setUserObject(client.getHostAddress());
                l.addListener(listener);
                l.setName("NUMCOUNT_" + client.getHostAddress());
                table.add(l).spaceRight(GameConstants.wToRelative(10)).spaceBottom(GameConstants.hToRelative(10)).align(Align.center);
                table.row();
            }
        } else {
            Label l = (Label) uiTable.findActor("NUMCOUNT_" + client.getHostAddress());
            if (l != null)
                l.setText(client.getPlayerSlots().toString());
        }
    }

    @Override
    public void onClientBeginGame(ByteArrayInputStream data) {
    }

    @Override
    public void onStartGame(ByteArrayInputStream data) {
    }

    @Override
    public void onNextRound(ByteArrayInputStream data) {
    }

    @Override
    public void onClientDisconnected(BotEClient client) {
        synchronized (this) {
            triedAddresses.remove(client.getHostAddress());
            client.dispose();
            foundClients.remove(client);
        }

        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                Table table = (Table) uiTable.findActor("HOSTSCROLLER");
                if (table != null)
                    clearHostScroller(table);
            }
        });
    }
}
