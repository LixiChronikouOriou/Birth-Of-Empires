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
import com.blotunga.bote.network.NetworkPlayer.PlayerType;

public class MsgChosenRaces {
    String host;
    ArrayMap<String, NetworkPlayer> players;

    public MsgChosenRaces() {
        this(null, "");
    }

    public MsgChosenRaces(String[] races, String host) {
        this.host = host;
        players = new ArrayMap<String, NetworkPlayer>();
        if (races != null)
            for (String r : races)
                players.put(r, new NetworkPlayer());
    }

    public void setPlayedByClient(String race, String userName) {
        NetworkPlayer p = players.get(race);
        p.type = PlayerType.PlayerClient;
        p.user = userName;
    }

    public void setPlayedByServer(String race, String userName) {
        NetworkPlayer p = players.get(race);
        p.type = PlayerType.PlayerClient;
        p.user = userName;
    }

    public void setRaceDisabled(String race) {
        NetworkPlayer p = players.get(race);
        p.type = PlayerType.PlayerDisabled;
        p.user = "";        
    }

    public boolean isPlayedByClient(String race) {
        return players.get(race).type == PlayerType.PlayerClient;
    }

    public boolean isPlayedByServer(String race) {
        return players.get(race).type == PlayerType.PlayerServer;
    }

    public boolean isRaceDisabled(String race) {
        return players.get(race).isDisabled();
    }

    public String getUserName(String race) {
        return players.get(race).user;
    }
}
