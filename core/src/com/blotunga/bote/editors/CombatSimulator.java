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

package com.blotunga.bote.editors;

import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.ObjectIntMap;
import com.badlogic.gdx.utils.IntMap.Entry;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.races.Minor;
import com.blotunga.bote.ships.Combat;
import com.blotunga.bote.ships.Ships;

public class CombatSimulator extends DefaultScreen{
    private Array<Ships> involvedShips;
    private Combat combat;
    int cnt = 0;
    ObjectIntMap<String> winner;
    
    public CombatSimulator(ResourceManager game, IntMap<IntArray> participants) {
        super(game);
        involvedShips = new Array<Ships>();
        for (Iterator<Entry<IntArray>> it = participants.entries().iterator(); it.hasNext();) {
            Entry<IntArray> e = it.next();
            for (int i = 0; i < e.value.size; i++) {
                int id = e.value.get(i);
                buildShip(e.key, id);                
            }
        } 
    }

    @Override
    public void show() {
        Gdx.graphics.setContinuousRendering(true);
        combat = new Combat(game.getRaceController());
        combat.setInvolvedShips(involvedShips, null);
        if (!combat.isReadyForCombat())
            return;

        combat.preCombatCalculation();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        if (combat != null && combat.isReadyForCombat()) {
             combat.calculateCombatSingleTick();
        }
        if (combat != null && !combat.isReadyForCombat()) {
            winner = combat.calculateWinner();
            System.err.println(winner.size);
            game.setScreen(((ScreenManager)game).getPreviousScreen());
        }
    }

    @Override
    public void hide() {
        Gdx.graphics.setContinuousRendering(false);
    }

    private void buildShip(int race, int id) {
        Ships ship = new Ships(game.getShipInfos().get(id));
        if (race != 255)
            ship.setOwner(game.getRaceController().getMajors().getValueAt(race - 1).getRaceId());
        else {
            for (int i = 0; i < game.getRaceController().getMinors().size; i++) {
                Minor m = game.getRaceController().getMinors().getValueAt(i);
                if (m.getHomeSystemName().equals(game.getShipInfos().get(id).getOnlyInSystem())) {
                    ship.setOwner(m.getRaceId());
                    break;
                }
            }
        }
        if (ship.getStealthPower() > 3)
            ship.setCloak(true);
        involvedShips.add(ship);
    }
}
