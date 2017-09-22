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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.DeflaterOutputStream;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.network.NetworkHandler.NetworkCallbackType;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;

public class BotEClient implements Disposable {
    public enum ClientState {
        ClientStateDisconnected,
        ClientStatePerpareGame,     // the client is connected, now the races are selected
        ClientStatePlaying,         // the game is running
        ClientStateWaitForData;     // the game is running but the client is waiting for data regarding the next round or combat data from the server
    }

    Client client;
    ClientState state;
    ArrayMap<String, NetworkPlayer> players;
    Array<NetworkHandler> listeners;
    ByteArrayInputStream stream;
    ResourceManager manager;

    public BotEClient(final ResourceManager manager) {
        this.manager = manager;
        players = new ArrayMap<String, NetworkPlayer>();
        listeners = new Array<NetworkHandler>();
        state = ClientState.ClientStateDisconnected;

        client = new Client(8388608, 1048576);
        client.getKryo().setRegistrationRequired(false);
        client.addListener(new Listener() {
            @Override
            public void connected (Connection connection) {
                state = ClientState.ClientStatePerpareGame;
                connection.sendTCP(new MsgConnectionRequest(manager.getGameSettings().userName));
            }

            @Override
            public void disconnected (Connection connection) {
                state = ClientState.ClientStateDisconnected;
                //TODO: handle case
            }

            @Override
            public void received (Connection connection, Object object) {
                if (object instanceof MsgChosenRaces)
                    handleChosenRaces((MsgChosenRaces) object);

                if (object instanceof MsgWaitSetup)
                    handleWaitSetup((MsgWaitSetup) object);

                if (object instanceof MsgBeginGame)
                    handleBeginGame((MsgBeginGame) object);

                if (object instanceof MsgStartGame)
                    handleStartGame((MsgStartGame) object);

                if (object instanceof MsgNextRound)
                    handleNextRound((MsgNextRound) object);
            }
        });
    }

    public void connect(String a) {
        final int port = manager.getGameSettings().tcpIpPort;
        final String addr = a.isEmpty() ? manager.getGameSettings().lastUsedIP : a;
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

    public void endOfRound() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Output out = new Output(new DeflaterOutputStream(bytes));
        manager.getUniverseMap().writeEndOfRoundData(manager.getKryo(), out);
        out.close();

        MsgEndOfRound msg = new MsgEndOfRound(bytes.toByteArray());
        client.sendTCP(msg);
        state = ClientState.ClientStateWaitForData;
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
        Thread th = new Thread("ClientNextRound") {
            public void run() {
                callListenerCallback(NetworkCallbackType.OnNextRound);
            }
        };
        th.start();//running callback in thread because it might be locked by a semaphore
    }

    public void handleStartGame(MsgStartGame msg) {
        state = ClientState.ClientStatePlaying;
        stream = msg.getStream();
        callListenerCallback(NetworkCallbackType.OnStartGame);
    }

    public ClientState getState() {
        return state;
    }

    public void updateConnection() {
        client.sendTCP(new MsgConnectionRequest(manager.getGameSettings().userName));
    }

    public void addListener(NetworkHandler listener) {
        listeners.add(listener);
    }

    public void removeListener(NetworkHandler listener) {
        listeners.removeValue(listener, true);
    }

    public ArrayMap<String, NetworkPlayer> getPlayers() {
        return players;
    }

    public ByteArrayInputStream getStream() {
        return stream;
    }

    public void callListenerCallback(final NetworkCallbackType type) {
        for (NetworkHandler ls : listeners) {
            try {
                ((Object) ls).getClass().getMethod(type.name).invoke(ls);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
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
