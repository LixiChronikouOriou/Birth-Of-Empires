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

public interface NetworkHandler {
    public enum NetworkCallbackType {
        OnClientChangedRaces("onClientChangedRaces"),
        OnClientBeginGame("onClientBeginGame"),
        OnClientWaitSetup("onClientWaitSetup"),
        OnStartGame("onStartGame"),
        OnNextRound("onNextRound"),
        OnClientDisconnected("onClientDisconnected");

        String name;

        private NetworkCallbackType(String name) {
            this.name = name;
        }
    }

    public void onClientChangedRaces(BotEClient client);
    public void onClientBeginGame(ByteArrayInputStream data);
    public void onClientWaitSetup();
    public void onStartGame(ByteArrayInputStream data);
    public void onNextRound(ByteArrayInputStream data);
    public void onClientDisconnected(BotEClient client);
    //TODO: the rest
}
