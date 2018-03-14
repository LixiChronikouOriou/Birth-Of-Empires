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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.network.NetworkPlayer.PlayerType;
import com.blotunga.bote.races.Major;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;

public class BotEServer implements Disposable {
    enum ServerState {
        ServerStateStopped,     // stopped
        ServerStateCollecting,  // waiting for players
        ServerStatePlaying      // game in progress
    };

    class BotEConnection {
        String userName = "";        //user
        String race = "";
        MsgEndOfRound data;
    }

    Server server;
    ServerState state;
    ArrayMap<Connection, BotEConnection> connections;
    ResourceManager manager;

    public BotEServer(ResourceManager manager) {
        this.manager = manager;
        connections = new ArrayMap<Connection, BotEConnection>();
        state = ServerState.ServerStateStopped;
        server = new Server(8388608, 1048576);
        server.getKryo().setRegistrationRequired(false);
        server.addListener(new Listener() {
            public void connected (Connection connection) {
                if (state != ServerState.ServerStateCollecting)
                    connection.close();
                BotEConnection bc = new BotEConnection();
                connections.put(connection, bc);
                sendChosenRaces();
            }

            public void disconnected (Connection connection) {
                if (connections.get(connection) != null) {
                    connections.get(connection).race = "";
                    connections.removeKey(connection);
                }
                if (state == ServerState.ServerStateCollecting)
                    sendChosenRaces();
                //TODO: send client lost message
            }

            public void received (Connection connection, Object object) {
               if (object instanceof MsgConnectionRequest) {
                  MsgConnectionRequest request = (MsgConnectionRequest)object;
                  connections.get(connection).userName = request.userName;
                  sendChosenRaces();
               }

               if (object instanceof MsgRequestRace) {
                   MsgRequestRace request = (MsgRequestRace) object;
                   connections.get(connection).race = request.race;
                   sendChosenRaces();
               }

               if (object instanceof MsgEndOfRound) {
                   MsgEndOfRound request = (MsgEndOfRound) object;
                   handleEndOfRound(request, connection);
               }
            }
         });
    }

    public void listen() {
        int port = manager.getGameSettings().tcpIpPort;
        state = ServerState.ServerStateCollecting;
        try {
            server.start();
            server.bind(port, port);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendChosenRaces() {
        MsgChosenRaces cr = calcChoosenRaces();
        for (int i = 0; i < connections.size; i++)
            sendChosenRaces(connections.getKeyAt(i), cr);
    }

    public MsgChosenRaces calcChoosenRaces() {
        ArrayMap<String, Major> majors =  manager.getRaceController().getMajors();
        String[] races = new String[majors.size];
        for (int i = 0; i < majors.size; i++)
            races[i] = majors.getKeyAt(i);
        MsgChosenRaces cr = new MsgChosenRaces(races, manager.getGameSettings().userName);
        NetworkPlayer p = cr.players.get(manager.getRaceController().getPlayerRaceString());

        for (int i = 0; i < connections.size; i++) {
            BotEConnection bc = connections.getValueAt(i);
            p = cr.players.get(bc.race);
            if (p != null) {
                p.type = PlayerType.PlayerClient;
                p.user = bc.userName;
                Gdx.app.debug("BotEServer", p.user + " " + bc.race);
            }
        }

        for (int i = 0; i < majors.size; i++) {
            Major major = majors.getValueAt(i);
            p = cr.players.get(major.getRaceId());
            if(p!= null) {
                if(major.isDisabled()) {
                    p.type = PlayerType.PlayerDisabled;
                    Gdx.app.debug("BotEServer", major.getRaceId() + " is disabled");
                } else if (p.type == PlayerType.PlayerNone) {
                    p.type = PlayerType.PlayerServer;
                    Gdx.app.debug("BotEServer", major.getRaceId() + " is AI");
                }
            }
        }
        return cr;
    }

    public void sendChosenRaces(Connection connection, MsgChosenRaces cr) {
        connection.sendTCP(cr);
    }

    public void setupGame() {
        state = ServerState.ServerStatePlaying;
        for (int i = 0; i < connections.size; i++) {
            BotEConnection bc = connections.getValueAt(i);
            if (bc.race.isEmpty()) { //disconnect clients without a race
                connections.getKeyAt(i).close();
            }
        }
        sendChosenRaces();

        MsgWaitSetup msg = new MsgWaitSetup();
        for (int i = 0; i < connections.size; i++)
            connections.getKeyAt(i).sendTCP(msg);
    }

    public void beginGame() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Output out = new Output(new DeflaterOutputStream(bytes));
        manager.writeBeginGameData(manager.getKryo(), out);
        out.close();

        MsgBeginGame msg = new MsgBeginGame(bytes.toByteArray());
        for (int i = 0; i < connections.size; i++)
            connections.getKeyAt(i).sendTCP(msg);
    }

    public void startGame() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Output out = new Output(new DeflaterOutputStream(bytes));
        manager.getUniverseMap().writeNextRoundData(manager.getKryo(), out);
        out.close();

        MsgStartGame msg = new MsgStartGame(bytes.toByteArray());
        for (int i = 0; i < connections.size; i++) {
            connections.getKeyAt(i).sendTCP(msg);
        }
    }

    public void nextRound() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Output out = new Output(new DeflaterOutputStream(bytes));
        manager.getUniverseMap().writeNextRoundData(manager.getKryo(), out);
        out.close();

        MsgNextRound msg = new MsgNextRound(bytes.toByteArray());
        for (int i = 0; i < connections.size; i++) {
            connections.getKeyAt(i).sendTCP(msg);
        }
    }

    private void handleEndOfRound(MsgEndOfRound msg, Connection connection) {
        BotEConnection bcon = connections.get(connection);
        bcon.data = msg;

        boolean receivedAll = true;
        for (int i = 0; i < connections.size; i++)
            if (connections.getValueAt(i).data == null)
                receivedAll = false;

        if (receivedAll) {
            Gdx.app.postRunnable(new Runnable() {
                @Override
                public void run() {
                    for (int i = 0; i < connections.size; i++) {
                        if (connections.getValueAt(i).data != null) {
                            BotEConnection bcon  = connections.getValueAt(i);
                            Input in = new Input(new InflaterInputStream(bcon.data.getStream()));
                            manager.getUniverseMap().readEndRoundData(manager.getKryo(), in, bcon.race);
                            connections.getValueAt(i).data = null; //reset data
                        }
                    }

                    Thread th = new Thread("NextRound") {
                        @Override
                        public void run() {
                            manager.getUniverseMap().nextRound();
                            Gdx.app.postRunnable(new Runnable() {
                                @Override
                                public void run() {
                                    nextRound();
                                }
                            });
                        }
                    };
                    th.start();
                }
            });
        }
    }

    public void close() {
        if (state != ServerState.ServerStateStopped) {
            state = ServerState.ServerStateStopped;
            server.stop();
        }
    }

    @Override
    public void dispose() {
        try {
            if (state != ServerState.ServerStateStopped) {
                server.stop();
                server.dispose();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
