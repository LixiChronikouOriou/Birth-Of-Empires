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

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.network.NetworkPlayer.PlayerType;
import com.esotericsoftware.minlog.Log;

public class MultiPlayerManager implements Disposable {
    private boolean multiPlayer;
    private BotEClient client;
    private BotEServer server;
    private boolean isServer;
    private Array<BotEClient> pollClients;

    public MultiPlayerManager(ResourceManager manager) {
        //Log.set(1);
        client = new BotEClient(manager);
        server = new BotEServer(manager);
        pollClients = new Array<BotEClient>();
    }

    public void setServer() {
        isServer = true;
    }

    public void clearServer() {
        isServer = false;
    }

    public void connectClient(String addr) {
        client.connect(addr);
    }

    public void stopClient() {
        client.disconnect();
    }

    public void stop() {
        stopClient();
        server.close();
    }

    public void setMultiPlayer(boolean multi) {
        multiPlayer = multi;
    }

    public boolean isMultiPlayer() {
        return multiPlayer;
    }

    public Array<BotEClient> pollClients() {
        return pollClients;
    }

    public BotEClient getClient() {
        return client;
    }

    public BotEServer getServer() {
        return server;
    }

    public boolean isServer() {
        return isServer;
    }

    public ArrayMap<String, NetworkPlayer> getPlayers() {
        return client.getPlayers();
    }

    @Override
    public void dispose() {
        stop();
        server.dispose();
        client.dispose();
    }

    public boolean isSelected(String selectedRace) {
        if (getPlayers().get(selectedRace) == null)
            return false;
        return getPlayers().get(selectedRace).type == PlayerType.PlayerClient;
    }
}
