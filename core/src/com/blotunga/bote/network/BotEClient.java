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

package com.blotunga.bote.network;

import java.io.IOException;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.network.NetworkHandler.NetworkCallbackType;
import com.blotunga.bote.ui.screens.MainMenu;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.KryoSerialization;
import com.esotericsoftware.kryonet.Listener;

public class BotEClient extends NetworkElement implements Disposable {
    public enum ClientState {
        ClientStateDisconnected,
        ClientStatePerpareGame,     // the client is connected, now the races are selected
        ClientStatePlaying,         // the game is running
        ClientStateWaitForData;     // the game is running but the client is waiting for data regarding the next round or combat data from the server
    }

    Client client;
    ClientState state;

    public BotEClient(final ResourceManager manager) {
        super(manager);
        state = ClientState.ClientStateDisconnected;

        client = new Client(8388608, 1048576, new KryoSerialization(manager.getMultiPlayerManager().kryo));
        client.addListener(new Listener() {
            @Override
            public void connected (Connection connection) {
                state = ClientState.ClientStatePerpareGame;
                connection.sendTCP(new MsgConnectionRequest(manager.getGameSettings().userName));
                Gdx.app.postRunnable(new Runnable() {
                    @Override
                    public void run() {
                        ((MainMenu) manager.getScreen()).showRaceSelection();
                    }
                });
            }

            @Override
            public void disconnected (Connection connection) {
                state = ClientState.ClientStateDisconnected;
            }

            @Override
            public void received (Connection connection, Object object) {
                if (object instanceof MsgChosenRaces)
                    handleChosenRaces((MsgChosenRaces) object);

                if (object instanceof MsgWaitSetup)
                    handleWaitSetup((MsgWaitSetup) object);

                if (object instanceof MsgBeginGame)
                    handleBeginGame((MsgBeginGame) object);

                if (object instanceof MsgNextRound)
                    handleNextRound((MsgNextRound) object);
            }
        });
    }

    public void connect() {
        final int port = manager.getGameSettings().tcpIpPort;
        final String addr = manager.getGameSettings().lastUsedIP;
        Thread th = new Thread() {
            @Override
            public void run() {
                client.start();
                try {
                    client.connect(1000, addr, port, port);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        };
        th.start();
    }

    public void requestRace(String race) {
        MsgRequestRace msg = new MsgRequestRace(race);
        client.sendTCP(msg);
    }

    private void handleChosenRaces(MsgChosenRaces cr) {
        if (state != ClientState.ClientStatePerpareGame) {
            Gdx.app.error("BotEClient", "handleChosenRaces wrong state");
            return;
        }

        players.clear();
        players.putAll(cr.players);
        callListenerCallback(NetworkCallbackType.OnClientChangedRaces);
    }

    private void handleBeginGame(MsgBeginGame bg) {
        stream = bg.getStream();
        callListenerCallback(NetworkCallbackType.OnClientBeginGame);
    }

    private void handleWaitSetup(MsgWaitSetup msg) {
        state = ClientState.ClientStateWaitForData;
        callListenerCallback(NetworkCallbackType.OnClientWaitSetup);
    }

    public void handleNextRound(MsgNextRound msg) {
        state = ClientState.ClientStatePlaying;
        stream = msg.getStream();
        callListenerCallback(NetworkCallbackType.OnNextRound);
    }

    public ClientState getState() {
        return state;
    }

    @Override
    public void dispose() {
        state = ClientState.ClientStateDisconnected;
        client.stop();
        client.close();
        listeners.clear();
        try {
            client.dispose();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
