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
import java.net.InetAddress;
import java.util.List;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.zip.DeflaterOutputStream;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.network.NetworkHandler.NetworkCallbackType;
import com.blotunga.bote.utils.IntPoint;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;

public class BotEClient implements Disposable, Runnable {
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
    ResourceManager manager;
    Thread callbackThread;
    LinkedBlockingDeque<NetworkCallback<?>> pendingCallbacks;
    String hostUser;
    String hostAddress;

    public BotEClient(final ResourceManager manager) {
        this.manager = manager;
        players = new ArrayMap<String, NetworkPlayer>();
        listeners = new Array<NetworkHandler>();
        state = ClientState.ClientStateDisconnected;
        hostUser = "";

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
                callListenerCallback(new NetworkCallback<BotEClient>(NetworkCallbackType.OnClientDisconnected, BotEClient.this));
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

        pendingCallbacks = new LinkedBlockingDeque<NetworkCallback<?>>();
    }

    public void connect(String a) {
        final int port = manager.getGameSettings().tcpIpPort;
        hostAddress = a.isEmpty() ? manager.getGameSettings().lastUsedIP : a;
        Thread th = new Thread("NetworkClientThread") {
            @Override
            public void run() {
                client.start();
                try {
                    client.connect(1000, hostAddress, port, port);
                    callbackThread = new Thread(BotEClient.this);
                    callbackThread.start();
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

        hostUser = cr.host;
        players.clear();
        players.putAll(cr.players);
        pendingCallbacks.add(new NetworkCallback<BotEClient>(NetworkCallbackType.OnClientChangedRaces, this));
        //callListenerCallback(NetworkCallbackType.OnClientChangedRaces);
    }

    private void handleBeginGame(MsgBeginGame bg) {
        pendingCallbacks.add(new NetworkCallback<ByteArrayInputStream>(NetworkCallbackType.OnClientBeginGame, bg.getStream()));
        //callListenerCallback(NetworkCallbackType.OnClientBeginGame);
    }

    private void handleWaitSetup(MsgWaitSetup msg) {
        state = ClientState.ClientStateWaitForData;
        pendingCallbacks.add(new NetworkCallback<ByteArrayInputStream>(NetworkCallbackType.OnClientWaitSetup, null));
        //callListenerCallback(NetworkCallbackType.OnClientWaitSetup);
    }

    public void handleNextRound(MsgNextRound msg) {
        state = ClientState.ClientStatePlaying;
        pendingCallbacks.add(new NetworkCallback<ByteArrayInputStream>(NetworkCallbackType.OnNextRound, msg.getStream()));
        //callListenerCallback(NetworkCallbackType.OnNextRound);
    }

    public void handleStartGame(MsgStartGame msg) {
        state = ClientState.ClientStatePlaying;
        pendingCallbacks.add(new NetworkCallback<ByteArrayInputStream>(NetworkCallbackType.OnStartGame, msg.getStream()));
        //callListenerCallback(NetworkCallbackType.OnStartGame);
    }

    public ClientState getState() {
        return state;
    }

    public List<InetAddress> getServers() {
        return client.discoverHosts(manager.getGameSettings().tcpIpPort, 1000);
    }

    public String getHostUser() {
        return hostUser;
    }

    public String getHostAddress() {
        return hostAddress;
    }

    public IntPoint getPlayerSlots() {
        int maxPlayers = 0;
        int currentPlayers = 0;
        for (int i = 0; i < players.size; i++) {
            NetworkPlayer pl = players.getValueAt(i);
            if (!pl.isDisabled())
                maxPlayers++;
            if (pl.isInUse())
                currentPlayers++;
        }
        return new IntPoint(currentPlayers, maxPlayers);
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

    public void callListenerCallback(NetworkCallback<?> cb) {
        for (NetworkHandler ls : listeners) {
            try {
                if (cb.getParam() == null)
                    ((Object) ls).getClass().getMethod(cb.getCallback().name).invoke(ls);
                else
                    ((Object) ls).getClass().getMethod(cb.getCallback().name, cb.getParam().getClass()).invoke(ls, cb.getParam());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void disconnect() {
        state = ClientState.ClientStateDisconnected;
        client.stop();
        listeners.clear();
    }

    @Override
    public void dispose() {
        disconnect();
        try {
            client.dispose();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        while(client.isConnected()) {
            if (!pendingCallbacks.isEmpty()) {
                final NetworkCallback<?> cb = pendingCallbacks.pop();
                Gdx.app.postRunnable(new Runnable() {
                    @Override
                    public void run() {
                        callListenerCallback(cb);
                    }
                });
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
            }
        }
    }
}
