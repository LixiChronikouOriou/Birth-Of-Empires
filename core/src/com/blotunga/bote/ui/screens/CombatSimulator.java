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

package com.blotunga.bote.ui.screens;

import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.input.GestureDetector.GestureAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.ObjectIntMap;
import com.badlogic.gdx.utils.IntMap.Entry;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.races.Minor;
import com.blotunga.bote.races.Race;
import com.blotunga.bote.ships.Combat;
import com.blotunga.bote.ships.CombatShip;
import com.blotunga.bote.ships.Ships;
import com.blotunga.bote.ships.Torpedo;

public class CombatSimulator extends DefaultScreen {
    enum ViewState {
        StateXY("XY"),
        StateXZ("XZ");

        String stateStr;

        private ViewState(String stateStr) {
            this.stateStr = stateStr;
        }

        @Override
        public String toString() {
            return stateStr;
        }
    };

    private Combat combat;
    private ObjectIntMap<String> winner;
    private SpriteBatch batch;
    private InputMultiplexer inputs;
    private ViewState state;
    private Label axisLabel;
    private InputProcessor oldInputProcessor;
    private int speed;

    public CombatSimulator(ResourceManager game, IntMap<IntArray> participants) {
        super(game);
        initGui();
        Array<Ships> involvedShips = new Array<Ships>();
        for (Iterator<Entry<IntArray>> it = participants.entries().iterator(); it.hasNext();) {
            Entry<IntArray> e = it.next();
            for (int i = 0; i < e.value.size; i++) {
                int id = e.value.get(i);
                buildShip(involvedShips, e.key, id);
            }
        }
        combat = new Combat(game.getRaceController());
        combat.setInvolvedShips(involvedShips, null);

        if (!combat.isReadyForCombat())
            return;

        combat.preCombatCalculation();
    }

    public CombatSimulator(ResourceManager game, Combat combat) {
        super(game);
        this.combat = combat;
        initGui();
    }

    public void initGui() {
        batch = new SpriteBatch();
        inputs = new InputMultiplexer();
        state = ViewState.StateXY;
        speed = 100;
        GestureAdapter ad = new GestureAdapter() {
            @Override
            public boolean tap(float x, float y, int count, int button) {
                state = (state == ViewState.StateXY) ? ViewState.StateXZ : ViewState.StateXY;
                axisLabel.setText(state.toString() + " Speed: " + speed);
                return false;
            }
        };
        GestureDetector det = new GestureDetector(ad) {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Keys.PLUS)
                    speed += 10;
                if (keycode == Keys.MINUS)
                    speed -= 10;
                if (speed < 10)
                    speed = 10;
                if (speed > 100)
                    speed = 100;
                axisLabel.setText(state.toString() + " Speed: " + speed);
                return false;
            }
        };
        inputs.addProcessor(det);
        oldInputProcessor = Gdx.input.getInputProcessor();
        setInputProcessor(inputs);
        axisLabel = new Label(state.toString() + " Speed: " + speed, game.getSkin(), "mediumFont", Color.WHITE);
        axisLabel.setPosition(GameConstants.wToRelative(680), GameConstants.hToRelative(780));
        axisLabel.setSize(GameConstants.wToRelative(50), GameConstants.hToRelative(30));
    }

    @Override
    public void show() {
        Gdx.graphics.setContinuousRendering(true);
        for (int i = 0; i < combat.getInvolvedShips().size; i++) {
            combat.getInvolvedShips().get(i).loadSprite(game);
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        for (int i = 0; combat != null && combat.isReadyForCombat() && i < combat.getInvolvedShips().size; i++) {
            CombatShip cs = combat.getInvolvedShips().get(i);
            Vector3 coord = cs.getCoord().cpy();
            coord.x += Gdx.graphics.getWidth() / 2;
            coord.y += Gdx.graphics.getHeight() / 2;
            coord.z += Gdx.graphics.getHeight() / 2;

            cs.getSprite().setPosition(coord.x, state == ViewState.StateXY ? coord.y : coord.z);
            int hullP = (100 * cs.getShip().getHull().getCurrentHull()) / cs.getShip().getHull().getMaxHull();
            int shieldP = (100 * cs.getShip().getShield().getCurrentShield()) / cs.getShip().getShield().getMaxShield();
            ((Label) cs.getSprite().findActor("HITPOINTS")).setText(hullP + "%/" + shieldP + "%");
            if (cs.isCloaked())
                ((Image) cs.getSprite().findActor("GFX")).setColor(new Color(0.8f, 0.8f, 0.8f, 0.8f));
            else
                ((Image) cs.getSprite().findActor("GFX")).setColor(Color.WHITE);
            cs.getSprite().draw(batch, 1.0f);
            if (cs.getTarget() != null && cs.isFiring()) {
                Vector3 targetCoord = cs.getTarget().getCoord();
                Image img = cs.getSprite().findActor("GFX");
                targetCoord.x += Gdx.graphics.getWidth() / 2
                        + img.localToParentCoordinates(new Vector2(img.getOriginX(), img.getOriginY())).x / 2;
                targetCoord.y += Gdx.graphics.getHeight() / 2
                        + img.localToParentCoordinates(new Vector2(img.getOriginX(), img.getOriginY())).y / 2;
                targetCoord.z += Gdx.graphics.getHeight() / 2
                        + img.localToParentCoordinates(new Vector2(img.getOriginX(), img.getOriginY())).y / 2;
                coord.x += cs.getSprite().getWidth() / 2;
                coord.y += cs.getSprite().getHeight() / 2;
                coord.z += cs.getSprite().getHeight() / 2;
                Color color = Color.WHITE;
                Race owner = cs.getShip().getOwner();
                if (owner.isMajor())
                    color = ((Major) owner).getRaceDesign().clrGalaxySectorText;

                if (!cs.isPulsing())
                    img = drawLine(coord.x, targetCoord.x, state == ViewState.StateXY ? coord.y : coord.z,
                            state == ViewState.StateXY ? targetCoord.y : targetCoord.z, 2, color);
                else
                    img = drawDashedLine(coord.x, targetCoord.x, state == ViewState.StateXY ? coord.y : coord.z,
                            state == ViewState.StateXY ? targetCoord.y : targetCoord.z, 2, color, 3, 4);
                img.draw(batch, 1.0f);
            }
        }
        for (int i = 0; combat != null && combat.isReadyForCombat() && i < combat.getTorpedoes().size; i++) {
            Torpedo torp = combat.getTorpedoes().get(i);
            Sprite sp = new Sprite(new TextureRegion(game.getUiTexture("shippath")));
            Vector3 coord = torp.getCoord().cpy();
            coord.x += Gdx.graphics.getWidth() / 2 - GameConstants.wToRelative(20); //correct for shift
            coord.y += Gdx.graphics.getHeight() / 2 - GameConstants.wToRelative(20);
            coord.z += Gdx.graphics.getHeight() / 2 - GameConstants.wToRelative(20);

            sp.setPosition(coord.x, state == ViewState.StateXY ? coord.y : coord.z);
            sp.setScale(0.5f);
            sp.setColor(torp.getColor());
            sp.draw(batch);
        }
        axisLabel.draw(batch, 1.0f);
        batch.end();
        if (combat != null && combat.isReadyForCombat()) {
            combat.calculateCombatSingleTick();
        }
        try {
            Thread.sleep(100 - speed);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if (combat != null && !combat.isReadyForCombat()) {
            combat.calculateWinner();
            winner = combat.getWinner();
            String text = "";
            for (Iterator<ObjectIntMap.Entry<String>> it = winner.entries(); it.hasNext();) {
                ObjectIntMap.Entry<String> e = it.next();
                if (e.value == 1)
                    text = "Winner: " + e.key;
            }
            if (text.isEmpty())
                text = "Draw";
            System.err.println(text);
            axisLabel.setText(text);
            combat = null;
            Thread th = new Thread() {
                public void run() {
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            if (((ScreenManager) game).getPreviousScreen() != CombatSimulator.this)
                                game.setScreen(((ScreenManager) game).getPreviousScreen());
                        }
                    });
                }
            };
            th.start();
        }
    }

    @Override
    public void hide() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        setInputProcessor(oldInputProcessor);
        Gdx.graphics.setContinuousRendering(false);
    }

    private void buildShip(Array<Ships> involvedShips, int race, int id) {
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
