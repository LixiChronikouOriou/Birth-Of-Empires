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

import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.network.NetworkHandler.NetworkCallbackType;
import com.blotunga.bote.network.NetworkPlayer.PlayerType;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.KryoSerialization;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;

public class BotEServer extends NetworkElement implements Disposable {
    enum ServerState {
        ServerStateStopped,     // stopped
        ServerStateCollecting,  // waiting for players
        ServerStatePlaying      // game in progress
    };
    Server server;
    ServerState state;

    class BotEConnection {
        String userName;        //user
        String race;
    }

    ArrayMap<Connection, BotEConnection> connections;

    public BotEServer(ResourceManager manager) {
        super(manager);
        connections = new ArrayMap<Connection, BotEConnection>();
        state = ServerState.ServerStateStopped;
        server = new Server(16384, 2048, new KryoSerialization(manager.getKryo()));
        server.addListener(new Listener() {
            public void connected (Connection connection) {
                BotEConnection bc = new BotEConnection();
                connections.put(connection, bc);
                sendChosenRaces();
            }

            public void disconnected (Connection connection) {
                connections.get(connection).race = "";
                sendChosenRaces();
                connections.removeKey(connection);
            }

            public void received (Connection connection, Object object) {
               if (object instanceof ConnectionRequest) {
                  ConnectionRequest request = (ConnectionRequest)object;
                  connections.get(connection).userName = request.userName;
               }

               if (object instanceof RequestRace) {
                   RequestRace request = (RequestRace) object;
                   connections.get(connection).race = request.race;
                   sendChosenRaces();
               }
            }
         });
    }

    public void listen() {
        int port = manager.getGameSettings().tcpIpPort;
        state = ServerState.ServerStateCollecting;
        server.start();
        try {
            server.bind(port, port);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendChosenRaces() {
        ChosenRaces cr = calcChoosenRaces();
        for (int i = 0; i < connections.size; i++)
            sendChosenRaces(connections.getKeyAt(i), cr);
        callListenerCallback(NetworkCallbackType.OnClientChangedRaces);
    }

    public ChosenRaces calcChoosenRaces() {
        String[] races = manager.getRaceController().getMajors().keys;
        ChosenRaces cr = new ChosenRaces(races);
        NetworkPlayer p = cr.players.get(manager.getRaceController().getPlayerRaceString());
        if (p != null) {
            p.type = PlayerType.PlayerServer;
            p.user = manager.getGameSettings().userName;
        }

        for (int i = 0; i < connections.size; i++) {
            BotEConnection bc = connections.getValueAt(i);
            p = cr.players.get(bc.race);
            if (p != null) {
                p.type = PlayerType.PlayerClient;
                p.user = bc.userName;
            }
        }

        players.clear();
        players.putAll(cr.players);
        return cr;
    }

    public void sendChosenRaces(Connection connection, ChosenRaces cr) {
        connection.sendTCP(cr);
    }

    @Override
    public void dispose() {
        state = ServerState.ServerStateStopped;
        server.stop();
        server.close();
        try {
            server.dispose();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
