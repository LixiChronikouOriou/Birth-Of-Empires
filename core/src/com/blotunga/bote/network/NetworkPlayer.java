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

public class NetworkPlayer {
    enum PlayerType {
        PlayerNone,
        PlayerServer,
        PlayerClient,
        PlayerDisabled
    }

    PlayerType type;
    String user;

    public NetworkPlayer() {
        type = PlayerType.PlayerNone;
        user = "";
    }

    public String getUser() {
        return user;
    }

    public boolean isInUse() {
        return type == PlayerType.PlayerClient;
    }

    public boolean isDisabled() {
        return type == PlayerType.PlayerDisabled;
    }
}