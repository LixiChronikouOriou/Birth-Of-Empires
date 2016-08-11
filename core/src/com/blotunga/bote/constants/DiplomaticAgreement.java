/*
 * Copyright (C) 2014-2016 Blotunga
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

package com.blotunga.bote.constants;

public enum DiplomaticAgreement {
    WARPACT(-5, "WAR_PACT"),         // if partner agrees common war declaration
    DEFENCEPACT(-2, "DEFENCE_PACT"), // it can be offered except in alliance or war
    WAR(-1, "WAR"),		             // declaration of war
    NONE(0, ""),
    NAP(1, "NON_AGGRESSION"),
    TRADE(2, "TRADE_AGREEMENT"),     // trade possible with resources etc.
    FRIENDSHIP(3, "FRIENDSHIP"),     // diplomatic agreements with other races become visible
    COOPERATION(4, "COOPERATION"),   // shipyards and outposts can be used
    ALLIANCE(5, "ALLIANCE"),         // cooperation on a diplomatic level
    MEMBERSHIP(6, "MEMBERSHIP"),
    PRESENT(10, "PRESENT"),
    CORRUPTION(11, ""),
    REQUEST(12, "REQUEST");

    private int type;
    private String dbName;

    DiplomaticAgreement(int type, String name) {
        this.type = type;
        this.dbName = name;
    }

    public int getType() {
        return type;
    }

    public String getdbName() {
        return dbName;
    }
}
