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

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.network.NetworkHandler.NetworkCallbackType;

public class NetworkElement {
    ArrayMap<String, NetworkPlayer> players;
    Array<NetworkHandler> listeners;
    ByteArrayInputStream stream;
    ResourceManager manager;

    public NetworkElement(ResourceManager manager) {
        this.manager = manager;
        players = new ArrayMap<String, NetworkPlayer>();
        listeners = new Array<NetworkHandler>();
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
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                for (NetworkHandler ls : listeners) {
                    try {
                        ((Object) ls).getClass().getMethod(type.name).invoke(ls);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }
}
