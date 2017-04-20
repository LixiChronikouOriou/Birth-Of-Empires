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

import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.network.NetworkPlayer.PlayerType;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.minlog.Log;

public class MultiPlayerManager implements Disposable {
    private boolean multiPlayer;
    private boolean multiServer;
    private BotEClient client;
    private BotEServer server;
    private ResourceManager manager;
    Kryo kryo;

    public MultiPlayerManager(ResourceManager manager) {
        //Log.set(1);
        this.manager = manager;
        kryo = new Kryo();
        kryo.setRegistrationRequired(false);
    }

    public void startServer() {
        server = new BotEServer(manager);
        setMultiServer(true);
        server.listen();
    }

    public void connectClient() {
        client = new BotEClient(manager);
        setMultiServer(false);
        client.connect();
    }

    public void stop() {
        if (client != null) {
            client.dispose();
            client = null;
        }
        if (server != null) {
            server.dispose();
            server = null;
        }
        setMultiServer(false);
    }

    public void setMultiPlayer(boolean multi) {
        multiPlayer = multi;
    }

    public boolean isMultiPlayer() {
        return multiPlayer;
    }

    public void setMultiServer(boolean multi) {
        multiServer = multi;
    }

    public boolean isMultiServer() {
        return multiServer;
    }

    public BotEClient getClient() {
        return client;
    }

    public BotEServer getServer() {
        return server;
    }

    public ArrayMap<String, NetworkPlayer> getPlayers() {
        if (client != null)
            return client.getPlayers();
        else if (server != null)
            return server.getPlayers();
        else
            return null;
    }

    @Override
    public void dispose() {
        stop();
    }

    public boolean isSelected(String selectedRace) {
        if (getPlayers().get(selectedRace) == null)
            return false;
        return getPlayers().get(selectedRace).type != PlayerType.PlayerNone;
    }
}
