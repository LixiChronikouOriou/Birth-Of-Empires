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
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.KryoSerialization;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;

public class BotEServer implements Disposable {
    enum ServerState {
        ServerStateStopped,     // stopped
        ServerStateCollecting,  // waiting for players
        ServerStatePlaying      // game in progress
    };
    Server server;
    ResourceManager manager;
    ServerState state;

    class BotEConnection {
        Connection connection;
        String userName;        //user
        String race;
    }

    ArrayMap<Connection, BotEConnection> connections;

    public BotEServer(ResourceManager manager) {
        this.manager = manager;
        connections = new ArrayMap<Connection, BotEConnection>();
        state = ServerState.ServerStateStopped;
        server = new Server(16384, 2048, new KryoSerialization(manager.getKryo()));
        server.addListener(new Listener() {
            public void connected (Connection connection) {
                BotEConnection bc = new BotEConnection();
                bc.connection = connection;
                connections.put(connection, bc);
            }

            public void disconnected (Connection connection) {
                connections.removeKey(connection);
            }

            public void received (Connection connection, Object object) {
               if (object instanceof ConnectionRequest) {
                  ConnectionRequest request = (ConnectionRequest)object;
                  connections.get(connection).userName = request.userName;
                  System.out.println(request.userName + " connected");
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
