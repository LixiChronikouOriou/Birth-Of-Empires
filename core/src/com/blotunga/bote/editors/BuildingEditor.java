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

package com.blotunga.bote.editors;

import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.InputEvent.Type;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextArea;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldFilter;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldListener;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener.ChangeEvent;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.IntMap.Entry;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.PlanetType;
import com.blotunga.bote.constants.ResearchType;
import com.blotunga.bote.constants.ResourceTypes;
import com.blotunga.bote.constants.ShipRange;
import com.blotunga.bote.constants.ShipSize;
import com.blotunga.bote.constants.ShipSpecial;
import com.blotunga.bote.constants.ShipType;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.editors.ShipEditor.RaceInfo;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.races.Minor.RaceModType;
import com.blotunga.bote.races.Race.RaceType;
import com.blotunga.bote.ships.BeamWeapons;
import com.blotunga.bote.ships.ShipInfo;
import com.blotunga.bote.ships.TorpedoInfo;
import com.blotunga.bote.ships.TorpedoInfo.TorpedoStats;
import com.blotunga.bote.ships.TorpedoWeapons;
import com.blotunga.bote.starsystem.BuildingInfo;
import com.blotunga.bote.ui.screens.CombatSimulator;

public class BuildingEditor {
    /**
     * Helper class for RaceInfo
     */
    class RaceInfo {
        String name;
        int id;

        public RaceInfo(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof RaceInfo)
                return ((RaceInfo) obj).id == id;
            return false;
        }
    }

    private Skin skin;
    private ScreenManager game;
    private Stage stage;
    private ScrollPane buildingScroller;
    private Table buildingTable;
    private TextButtonStyle styleSmall;
    private TextureRegion selectTexture;
    private Color normalColor = Color.WHITE;
    private Color markColor = Color.CYAN;
    private Color oldColor;
    private Color oldWpColor = Color.WHITE;
    private Button buildingSelection = null;
    private int selectedItem = -1;
    private Table buildingInfoTable;
    private Array<Button> buildingItems;
    private BuildingInfo selectedBuildingInfo;
    private String loadedTexture;
    private boolean changeLock = false;
    private String focusItem = "";
    private TextField buildingFilter;
    private Table mainButtonTable;
    private boolean visible;

    public BuildingEditor(ScreenManager manager, Stage stage, Skin skin) {
        this.game = manager;
        this.skin = skin;
        this.stage = stage;

        buildingTable = new Table();
        buildingTable.align(Align.top);
        buildingScroller = new ScrollPane(buildingTable);
        buildingScroller.setScrollingDisabled(true, false);
        stage.addActor(buildingScroller);
        Rectangle rect = GameConstants.coordsToRelative(5, 770, 260, 725);
        buildingScroller.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        buildingTable.align(Align.topLeft);
        buildingScroller.setVisible(false);

        buildingFilter = new TextField("", skin);
        rect = GameConstants.coordsToRelative(5, 805, 260, 30);
        buildingFilter.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        buildingFilter.setTextFieldListener(new TextFieldListener() {
            @Override
            public void keyTyped(TextField textField, char c) {
                for (int i = 0; i < game.getShipInfos().size; i++) {
                    ShipInfo si = game.getShipInfos().get(i);
                    if (si.getShipClass().toLowerCase().contains(textField.getText().toLowerCase())) {
                        selectedItem = i;
                        show();
                        break;
                    }
                }
            }
        });
        stage.addActor(buildingFilter);

        mainButtonTable = new Table();
        mainButtonTable.align(Align.topLeft);
        rect = GameConstants.coordsToRelative(5, 40, 1430, 35);
        mainButtonTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(mainButtonTable);

        styleSmall = skin.get("small-buttons", TextButtonStyle.class);
        loadedTexture = "";
        selectTexture = manager.getUiTexture("listselect");

        buildingInfoTable = new Table();
        rect = GameConstants.coordsToRelative(270, 805, 1130, 730);
        stage.addActor(buildingInfoTable);
        buildingInfoTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        buildingInfoTable.align(Align.topLeft);
        buildingInfoTable.setVisible(false);
        buildingItems = new Array<Button>();
        stage.setKeyboardFocus(buildingTable);
        //FIXME: buildingInfoTable.debugAll();
        visible = false;
    }

    protected void saveBuildingInfosToFile() {
        String pathPrefix = Gdx.files.getLocalStoragePath();
        FileHandle statHandle = Gdx.files.absolute(pathPrefix + "/data/buildings/buildingstatlist.txt");
        FileHandle regionHandle = Gdx.files.absolute(pathPrefix + "/data" + GameConstants.getLocalePrefix()
                + "/buildings/buildinginfolist.txt");
        String statOut = "";
        String infoOut = "";
        for (int i = 0; i < game.getBuildingInfos().size; i++) {
            BuildingInfo bi = game.getBuildingInfos().get(i);
            statOut += i + "\n";
            infoOut += i + "\n";
            //TODO:
        }
        statHandle.writeString(statOut, false, "ISO-8859-1");
        regionHandle.writeString(infoOut, false, GameConstants.getCharset());
    }

    public void show() {
        visible = true;
        show(true, true);
    }

    public void show(boolean resetSelectedBuilding, boolean resetBuildingTable) {
        if (resetBuildingTable) {
            buildingItems.clear();
            buildingTable.clear();
            buildingTable.addListener(new InputListener() {
                @Override
                public boolean keyDown(InputEvent event, final int keycode) {
                    Button b = buildingItems.get(selectedItem);
                    switch (keycode) {
                        case Keys.DOWN:
                            selectedItem++;
                            break;
                        case Keys.UP:
                            selectedItem--;
                            break;
                        case Keys.HOME:
                            selectedItem = 0;
                            break;
                        case Keys.END:
                            selectedItem = buildingItems.size - 1;
                            break;
                        case Keys.PAGE_DOWN:
                            selectedItem += buildingScroller.getScrollHeight() / b.getHeight();
                            break;
                        case Keys.PAGE_UP:
                            selectedItem -= buildingScroller.getScrollHeight() / b.getHeight();
                            break;
                    }

                    if (BuildingEditor.this.isVisible()) {
                        if (selectedItem >= buildingItems.size)
                            selectedItem = buildingItems.size - 1;
                        if (selectedItem < 0)
                            selectedItem = 0;

                        b = buildingItems.get(selectedItem);
                        markBuildingListSelected(b);

                        Gdx.app.postRunnable(new Runnable() {
                            @Override
                            public void run() {
                                show();
                            }
                        });
                        Thread th = new Thread() {
                            @Override
                            public void run() {
                                try {
                                    Thread.sleep(150);
                                } catch (InterruptedException e) {
                                }
                                if (Gdx.input.isKeyPressed(keycode)) {
                                    Gdx.app.postRunnable(new Runnable() {
                                        @Override
                                        public void run() {
                                            InputEvent event = new InputEvent();
                                            event.setType(Type.keyDown);
                                            event.setKeyCode(keycode);
                                            buildingTable.fire(event);
                                        }
                                    });
                                }
                            }
                        };
                        th.start();
                    }

                    return false;
                }
            });

            for (int i = 0; i < game.getBuildingInfos().size; i++) {
                BuildingInfo bi = game.getBuildingInfos().get(i);
                Button.ButtonStyle bs = new Button.ButtonStyle();
                Button button = new Button(bs);
                Color color = normalColor;
                if (bi.getOwnerOfBuilding() != 0) {
                    Major major = game.getRaceController().getMajors().getValueAt(bi.getOwnerOfBuilding() - 1);
                    color = major.getRaceDesign().clrSector;
                }
                Label l = new Label(String.format("%04d", bi.getRunningNumber()) + ": " + bi.getBuildingName(), skin,
                        "mediumFont", Color.WHITE);
                l.setColor(color);
                l.setUserObject(new Integer(i));
                l.setEllipsis(true);
                button.add(l).width(buildingScroller.getWidth());
                button.setUserObject(l);
                ActorGestureListener gestureListener = new ActorGestureListener() {
                    @Override
                    public void tap(InputEvent event, float x, float y, int count, int button) {
                        Button b = (Button) event.getListenerActor();
                        markBuildingListSelected(b);
                        selectedItem = getIndex(b);
                        show(true, false);
                        stage.setKeyboardFocus(buildingTable);
                    }
                };
                button.addListener(gestureListener);

                if (bi.getBuildingName().toLowerCase().contains(buildingFilter.getText().toLowerCase())) {
                    buildingTable.add(button).align(Align.left);
                    buildingItems.add(button);
                    buildingTable.row();
                }
            }
        }
        buildingScroller.setVisible(true);
        buildingFilter.setVisible(true);
        drawMainButtonTable();

        Button btn = null;
        if (selectedItem != -1) {
            for (Button b : buildingItems) {
                if (selectedItem == getIndex(b)) {
                    btn = b;
                }
            }
        }
        if (btn == null) {
            if (buildingItems.size > 0) {
                btn = buildingItems.get(0);
                selectedItem = getIndex(btn);
            }
        }

        showBuildingInfo(resetSelectedBuilding);
        stage.draw();

        if (btn != null)
            markBuildingListSelected(btn);
    }

    private void showBuildingInfo(boolean resetSelectedBuilding) {
        buildingInfoTable.clear();
        if (selectedItem != -1) {
            //first row
            if (resetSelectedBuilding)
                selectedBuildingInfo = new BuildingInfo(game.getBuildingInfos().get(selectedItem));
            BuildingInfo bi = selectedBuildingInfo;
            Table table = new Table();
            Table container = new Table();
            TextField tf = new TextField(bi.getBuildingName(), skin);
            tf.setName("BUILDINGNAME");
            container.add(tf).width(GameConstants.wToRelative(200));
            container.row();
            loadedTexture = "graphics/buildings/" + bi.getGraphicFileName() + ".png";
            Image image = new Image(game.loadTextureImmediate(loadedTexture));
            image.addListener(new ActorGestureListener() {
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    if (count > 1) {
                        final TextField tf = new TextField(selectedBuildingInfo.getGraphicFileName(), skin);
                        Dialog dialog = new Dialog("Change building image:", skin) {
                            protected void result(Object object) {
                                if ((Boolean) object) {
                                    selectedBuildingInfo.setGraphicFileName(tf.getText());
                                    BuildingEditor.this.show(false, false);
                                }
                            }
                        }.text("New image name: ").button("Ok", true).button("Cancel", false).key(Keys.ENTER, true)
                                .key(Keys.ESCAPE, false).show(stage);
                        dialog.getContentTable().padTop(GameConstants.hToRelative(10));
                        dialog.getContentTable().add(tf).spaceTop(GameConstants.hToRelative(10))
                                .width(GameConstants.wToRelative(220));
                        dialog.getButtonTable().padTop(GameConstants.hToRelative(10));
                        dialog.getButtonTable().padBottom(GameConstants.hToRelative(10));
                        dialog.key(Keys.ENTER, true).key(Keys.ESCAPE, false);
                        dialog.invalidateHierarchy();
                        dialog.invalidate();
                        dialog.layout();
                        dialog.show(stage);
                    }
                }
            });
            container.add(image).width(GameConstants.wToRelative(140)).height(GameConstants.hToRelative(80)).spaceTop(GameConstants.hToRelative(5));
            table.add(container).width(GameConstants.wToRelative(200)).height(GameConstants.hToRelative(110));

            tf = new TextArea(bi.getBuildingDescription(), skin);
            tf.setName("DESCRIPTION");
            table.add(tf).width(GameConstants.wToRelative(920)).height(GameConstants.hToRelative(110))
                    .spaceLeft(GameConstants.wToRelative(10));
            buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
            buildingInfoTable.row();

            //second row
            table = new Table();
            Label l = new Label("ID: ", skin, "mediumFont", normalColor);
            table.add(l).width(GameConstants.wToRelative(35));

            tf = new TextField(bi.getRunningNumber() + "", skin);
            tf.setName("RUNNINGNUMBER");
            tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
            tf.setMaxLength(4);
            tf.setTextFieldListener(new TextFieldListener() {
                @Override
                public void keyTyped(TextField textField, char c) {
                    if (!textField.getText().isEmpty()) {
                        int id = Integer.parseInt(textField.getText());
                        if (id > game.getBuildingInfos().size)
                            textField.setText((game.getBuildingInfos().size) + "");
                        if (id < 1)
                            textField.setText(1 + "");
                    }
                }
            });
            table.add(tf).width(GameConstants.wToRelative(100)).spaceRight(GameConstants.wToRelative(10));

            l = new Label("Race: ", skin, "mediumFont", normalColor);
            table.add(l).width(GameConstants.wToRelative(60));
            Array<RaceInfo> races = new Array<BuildingEditor.RaceInfo>();
            for (int i = 1; i <= 6; i++)
                races.add(new RaceInfo(i, getRaceName(i)));
            races.add(new RaceInfo(0, getRaceName(0)));
            SelectBox<RaceInfo> buildingRaceSelect = new SelectBox<RaceInfo>(skin);
            buildingRaceSelect.setItems(races);
            buildingRaceSelect.setSelected(races.get(races.indexOf(new RaceInfo(bi.getOwnerOfBuilding(), getRaceName(bi.getOwnerOfBuilding())), false)));
            buildingRaceSelect.setName("RACE");

            table.add(buildingRaceSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(180))
                    .spaceRight(GameConstants.wToRelative(10));

            l = new Label("Upgradeable: ", skin, "mediumFont", normalColor);
            table.add(l).width(GameConstants.wToRelative(120));
            CheckBox upgradeable = new CheckBox("", skin);
            upgradeable.setChecked(bi.isUpgradeable());
            upgradeable.setName("UPGRADEABLE");
            upgradeable.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    saveBuildingInfo();
                }
            });
            table.add(upgradeable).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(15))
                .spaceRight(GameConstants.wToRelative(50));

            Array<String> sameClass = getBuildingsFromTheSameProdTypeAndRace(bi);
            l = new Label("Predecessor: ", skin, "mediumFont", normalColor);
            table.add(l).width(GameConstants.wToRelative(120));
            SelectBox<String> buildingPredecessorSelect = new SelectBox<String>(skin);
            buildingPredecessorSelect.setItems(sameClass);
            if (bi.getPredecessorId() != 0)
                buildingPredecessorSelect.setSelected(bi.getPredecessorId() + ": " + game.getBuildingInfos().get(bi.getPredecessorId() - 1).getBuildingName());
            buildingPredecessorSelect.setName("PREDECESSOR");
            table.add(buildingPredecessorSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(280))
                    .spaceRight(GameConstants.wToRelative(10));

            buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
            buildingInfoTable.row();

            //TODO:
        }
        buildingInfoTable.setVisible(true);
    }

    private boolean notZeroAndLarger(int first, int second) {
        return first != 0 && second != 0 && second < first;
    }

    private Array<String> getBuildingsFromTheSameProdTypeAndRace(BuildingInfo bi) {
        Array<String> candidates = new Array<String>();
        candidates.add("");
        for (int i = 0; i < game.getBuildingInfos().size; i++) {
            BuildingInfo other = game.getBuildingInfos().get(i);
            if (bi.getRunningNumber() != other.getRunningNumber() && bi.getOwnerOfBuilding() == other.getOwnerOfBuilding() && other.isUpgradeable()
                    && (       notZeroAndLarger(bi.getFoodProd(), other.getFoodProd())
                            || notZeroAndLarger(bi.getIndustryPointsProd(), other.getIndustryPointsProd())
                            || notZeroAndLarger(bi.getEnergyProd(), other.getEnergyProd())
                            || notZeroAndLarger(bi.getSecurityPointsProd(), other.getSecurityPointsProd())
                            || notZeroAndLarger(bi.getResearchPointsProd(), other.getResearchPointsProd())
                            || notZeroAndLarger(bi.getTitanProd(), other.getTitanProd())
                            || notZeroAndLarger(bi.getDeuteriumProd(), other.getDeuteriumProd())
                            || notZeroAndLarger(bi.getDuraniumProd(), other.getDuraniumProd())
                            || notZeroAndLarger(bi.getCrystalProd(), other.getCrystalProd())
                            || notZeroAndLarger(bi.getIridiumProd(), other.getIridiumProd())
                            || notZeroAndLarger(bi.getDeritiumProd(), other.getDeritiumProd())
                            || notZeroAndLarger(bi.getFoodBonus(), other.getFoodBonus())
                            || notZeroAndLarger(bi.getIndustryBonus(), other.getIndustryBonus())
                            || notZeroAndLarger(bi.getEnergyBonus(), other.getEnergyBonus())
                            || notZeroAndLarger(bi.getSecurityBonus(), other.getSecurityBonus())
                            || notZeroAndLarger(bi.getResearchBonus(), other.getResearchBonus())
                            || notZeroAndLarger(bi.getTitanBonus(), other.getTitanBonus())
                            || notZeroAndLarger(bi.getDeuteriumBonus(), other.getDeuteriumBonus())
                            || notZeroAndLarger(bi.getDuraniumBonus(), other.getDuraniumBonus())
                            || notZeroAndLarger(bi.getCrystalBonus(), other.getCrystalBonus())
                            || notZeroAndLarger(bi.getIridiumBonus(), other.getIridiumBonus())
                            || notZeroAndLarger(bi.getDeritiumBonus(), other.getDeritiumBonus())
                            || notZeroAndLarger(bi.getCredits(), other.getCredits())
                            || notZeroAndLarger(bi.getCreditsBonus(), other.getCreditsBonus())
                            || notZeroAndLarger(bi.getMoraleProdEmpire(), other.getMoraleProdEmpire())
                            || notZeroAndLarger(bi.getMoraleProd(), other.getMoraleProd())
                            || notZeroAndLarger(bi.getAddedTradeRoutes(), other.getAddedTradeRoutes())
                            || notZeroAndLarger(bi.getAllResourceBonus(), other.getAllResourceBonus())
                            || notZeroAndLarger(bi.getBarrackSpeed(), other.getBarrackSpeed())
                            || notZeroAndLarger(bi.getBioTechBonus(), other.getBioTechBonus())
                            || notZeroAndLarger(bi.getBuildingBuildSpeed(), other.getBuildingBuildSpeed())
                            || notZeroAndLarger(bi.getComputerTechBonus(), other.getComputerTechBonus())
                            || notZeroAndLarger(bi.getConstructionTechBonus(), other.getConstructionTechBonus())
                            || notZeroAndLarger(bi.getEconomySabotageBonus(), other.getEconomySabotageBonus())
                            || notZeroAndLarger(bi.getEconomySpyBonus(), other.getEconomySpyBonus())
                            || notZeroAndLarger(bi.getEnergyTechBonus(), other.getEnergyTechBonus())
                            || notZeroAndLarger(bi.getGroundDefend(), other.getGroundDefend())
                            || notZeroAndLarger(bi.getGroundDefendBonus(), other.getGroundDefendBonus())
                            || notZeroAndLarger(bi.getHitPoints(), other.getHitPoints())
                            || notZeroAndLarger(bi.getIncomeOnTradeRoutes(), other.getIncomeOnTradeRoutes())
                            || notZeroAndLarger(bi.getInnerSecurityBonus(), other.getInnerSecurityBonus())
                            || notZeroAndLarger(bi.getMilitarySabogateBonus(), other.getMilitarySabogateBonus())
                            || notZeroAndLarger(bi.getMilitarySpyBonus(), other.getMilitarySpyBonus())
                            || notZeroAndLarger(bi.getPropulsionTechBonus(), other.getPropulsionTechBonus())
                            || notZeroAndLarger(bi.getResearchSabotageBonus(), other.getResearchSabotageBonus())
                            || notZeroAndLarger(bi.getResearchSpyBonus(), other.getResearchSpyBonus())
                            || notZeroAndLarger(bi.getResistance(), other.getResistance())
                            || notZeroAndLarger(bi.getScanPower(), other.getScanPower())
                            || notZeroAndLarger(bi.getScanPowerBonus(), other.getScanPowerBonus())
                            || notZeroAndLarger(bi.getScanRange(), other.getScanRange())
                            || notZeroAndLarger(bi.getScanRangeBonus(), other.getScanRangeBonus())
                            || notZeroAndLarger(bi.getShieldPower(), other.getShieldPower())
                            || notZeroAndLarger(bi.getShieldPowerBonus(), other.getShieldPowerBonus())
                            || notZeroAndLarger(bi.getShipBuildSpeed(), other.getShipBuildSpeed())
                            || notZeroAndLarger(bi.getShipDefend(), other.getShipDefend())
                            || notZeroAndLarger(bi.getShipDefendBonus(), other.getShipDefendBonus())
                            || notZeroAndLarger(bi.getShipRecycling(), other.getShipRecycling())
                            || notZeroAndLarger(bi.getShipTraining(), other.getShipTraining())
                            || notZeroAndLarger(bi.getShipYardSpeed(), other.getShipYardSpeed())
                            || notZeroAndLarger(bi.getTroopBuildSpeed(), other.getTroopBuildSpeed())
                            || notZeroAndLarger(bi.getTroopTraining(), other.getTroopTraining())
                            || notZeroAndLarger(bi.getUpdateBuildSpeed(), other.getUpdateBuildSpeed())
                            || notZeroAndLarger(bi.getWeaponTechBonus(), other.getWeaponTechBonus())
                            )) {
                candidates.add(other.getRunningNumber() + ": " + other.getBuildingName());
            }
        }
        return candidates;
    }

    private void refocusAfterChange() {
        Actor newActor = buildingInfoTable.findActor(focusItem);
        stage.setKeyboardFocus(newActor);
        if (newActor instanceof TextField) {
            TextField tf = (TextField) newActor;
            tf.setCursorPosition(tf.getText().length());
        }
    }

    private void updateResources() {
        BuildingInfo bi = selectedBuildingInfo;
        //FIXME: do we need this?
    }

    private String getRaceName(int buildingNumber) {
        ArrayMap<String, Major> majors = game.getRaceController().getMajors();
        for (int i = 0; i < majors.size; i++) {
            Major major = majors.getValueAt(i);
            if (buildingNumber == major.getRaceBuildingNumber())
                return major.getName();
        }
        return "Minor Race";
    }

    private String getTextFieldValue(String name) {
        return ((TextField) buildingInfoTable.findActor(name)).getText();
    }

    @SuppressWarnings("rawtypes")
    private Object getSelectBoxValue(String name) {
        return ((SelectBox) buildingInfoTable.findActor(name)).getSelected();
    }

    private boolean getCheckBoxValue(String name) {
        return ((CheckBox) buildingInfoTable.findActor(name)).isChecked();
    }

    private int parseIntDefault(String text) {
        return parseIntDefault(text, 0);
    }

    private int parseIntDefault(String text, int def) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private int getPredecessorId(String val) {
        int res = 0;
        if (!val.isEmpty())
            res = Integer.parseInt(val.split(": ")[0]);
        return res;
    }

    private void saveBuildingInfo() {
        BuildingInfo bi = selectedBuildingInfo;
        bi.setRunningNumber(parseIntDefault(getTextFieldValue("RUNNINGNUMBER")));
        bi.setBuildingName(getTextFieldValue("BUILDINGNAME"));
        bi.setBuildingDescription(getTextFieldValue("DESCRIPTION"));
        bi.setOwnerOfBuilding(((RaceInfo) getSelectBoxValue("RACE")).getId());
        bi.setUpgradeable(getCheckBoxValue("UPGRADEABLE"));
        bi.setPredecessorId(getPredecessorId((String) getSelectBoxValue("PREDECESSOR")));
        //TODO:
        /*        ShipInfo si = selectedBuildingInfo;
                si.setType((ShipType) getSelectBoxValue("TYPE"));
                si.setSize((ShipSize) getSelectBoxValue("SIZE"));
                si.setManeuverabilty(((ManeuverAbility) getSelectBoxValue("MANEUVER")).toInt());
                for (int i = 0; i < ResearchType.UNIQUE.getType(); i++) {
                    ResearchType rt = ResearchType.fromIdx(i);
                    si.setResearch(rt, parseIntDefault(getTextFieldValue(rt.getKey())));
                }
                for (int i = 0; i < ResourceTypes.FOOD.getType(); i++) {
                    ResourceTypes rt = ResourceTypes.fromResourceTypes(i);
                    si.setNeededResource(rt, parseIntDefault(getTextFieldValue(rt.getName() + "_BASE")));
                }
                si.setNeededIndustryBase(parseIntDefault(getTextFieldValue("INDUSTRY_BASE")));
                si.setOnlyInSystem(getTextFieldValue("ONLY_IN"));
                int baseHull = parseIntDefault(getTextFieldValue("BASE_HULL"));
                int hullMaterial = ((ResourceTypes) getSelectBoxValue("MATERIAL")).getType();
                boolean doubleHull = getCheckBoxValue("DOUBLE_HULL");
                boolean ablativeHull = getCheckBoxValue("ABLATIVE_HULL");
                boolean polarisedHull = getCheckBoxValue("POLARISED_HULL");
                si.getHull().modifyHull(doubleHull, baseHull, hullMaterial, ablativeHull, polarisedHull);
                int maxShield = parseIntDefault(getTextFieldValue("MAX_SHIELD"));
                int shieldType = parseIntDefault(getTextFieldValue("SHIELD_TYPE"));
                boolean regenerative = getCheckBoxValue("REGENERATIVE_SHIELD");
                si.getShield().modifyShield(maxShield, shieldType, regenerative);
                si.setSpeed(parseIntDefault(getTextFieldValue("SPEED")));
                si.setRange(((ShipRange) getSelectBoxValue("RANGE")));
                si.setScanPower(parseIntDefault(getTextFieldValue("SCANPOWER")));
                si.setScanRange(parseIntDefault(getTextFieldValue("SCANRANGE")));
                si.setStealthGrade(parseIntDefault(getTextFieldValue("STEALTH")));
                si.setStorageRoom(parseIntDefault(getTextFieldValue("STORAGE")));
                si.setStationBuildPoints(parseIntDefault(getTextFieldValue("STATIONPOINTS")));
                si.setColonizePoints(parseIntDefault(getTextFieldValue("COLONYPOINTS")));
                si.setMaintenanceCosts(parseIntDefault(getTextFieldValue("UPKEEP")));
                si.setObsoletesClass(si.getObsoletesClassIdx((String) getSelectBoxValue("OBSOLETES")));
                si.setSpecial(0, (ShipSpecial) getSelectBoxValue("SPECIAL1"));
                si.setSpecial(1, (ShipSpecial) getSelectBoxValue("SPECIAL2"));*/
        updateResources();
    }

    public void hide() {
        visible = false;
        buildingFilter.setVisible(false);
        buildingScroller.setVisible(false);
        mainButtonTable.setVisible(false);
        buildingInfoTable.setVisible(false);
    }

    private void markBuildingListSelected(Button b) {
        if (buildingSelection != null) {
            buildingSelection.getStyle().up = null;
            buildingSelection.getStyle().down = null;
            ((Label) buildingSelection.getUserObject()).setColor(oldColor);
            if (!loadedTexture.isEmpty() && game.getAssetManager().isLoaded(loadedTexture) && selectedItem != getIndex(b)) {
                game.getAssetManager().unload(loadedTexture);
                loadedTexture = "";
            }
        }
        if (b == null)
            b = buildingSelection;
        Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        oldColor = new Color(((Label) b.getUserObject()).getColor());
        ((Label) b.getUserObject()).setColor(markColor);
        buildingSelection = b;
        selectedItem = getIndex(b);
        float buttonPos = b.getHeight() * selectedItem;
        float scrollerHeight = buildingScroller.getScrollHeight();
        float scrollerPos = buildingScroller.getScrollY();
        if (buttonPos + b.getHeight() / 2 - scrollerPos < 0) {
            buildingScroller.setScrollY(b.getHeight() * selectedItem - buildingScroller.getScrollHeight() * 2);
        } else if (buttonPos + b.getHeight() / 2 - scrollerPos > scrollerHeight) {
            buildingScroller.setScrollY(b.getHeight() * (selectedItem - buildingScroller.getScrollHeight() / b.getHeight() + 1));
        }
    }

    private int getIndex(Button b) {
        return (Integer) (((Label) b.getUserObject()).getUserObject());
    }

    private void drawMainButtonTable() {
        mainButtonTable.clear();
        TextButton addBtn = new TextButton("Add", styleSmall);
        addBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                BuildingInfo bi = new BuildingInfo();
                bi.setOwnerOfBuilding(1);
                bi.setRunningNumber(game.getBuildingInfos().size + 1);
                game.getBuildingInfos().add(bi);
                selectedItem = game.getBuildingInfos().size - 1;
                show();
            }
        });
        mainButtonTable.add(addBtn).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        TextButton copyBtn = new TextButton("Copy", styleSmall);
        copyBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                BuildingInfo bi = new BuildingInfo(game.getBuildingInfos().get(selectedItem));
                bi.setRunningNumber(game.getBuildingInfos().size + 1);
                game.getBuildingInfos().add(bi);
                selectedItem = game.getBuildingInfos().size - 1;
                show();
            }
        });
        mainButtonTable.add(copyBtn).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        TextButton removeBtn = new TextButton("Remove", styleSmall);
        removeBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                game.getBuildingInfos().removeIndex(selectedItem);
                for (int i = selectedItem; i < game.getBuildingInfos().size; i++) {
                    BuildingInfo bi = game.getBuildingInfos().get(i);
                    int newIdx = bi.getRunningNumber() - 1;
                    bi.setRunningNumber(newIdx);
                }
                show();
            }
        });
        mainButtonTable.add(removeBtn).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        TextButton buttonUpdate = new TextButton("Update", styleSmall);
        buttonUpdate.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                saveBuildingInfo();
                int newIdx = selectedBuildingInfo.getRunningNumber() - 1;
                selectedBuildingInfo.setRunningNumber(selectedItem + 1); //reset this for now
                game.getBuildingInfos().removeIndex(selectedItem);
                game.getBuildingInfos().insert(newIdx != selectedItem ? newIdx : selectedItem, selectedBuildingInfo);
                if (newIdx != selectedItem) {
                    for (int i = 0; i < game.getBuildingInfos().size; i++) {
                        BuildingInfo bi = game.getBuildingInfos().get(i);
                        if (bi.getPredecessorId() != 0) {
                            for (int j = 0; j < game.getBuildingInfos().size; j++) {
                                if (bi.getPredecessorId() == game.getBuildingInfos().get(j).getRunningNumber()) {
                                    bi.setPredecessorId(j + 1);
                                    break;
                                }
                            }
                        }
                        for (int k = 0; k < game.getRaceController().getMajors().size; k++) {
                            if (bi.getBuildingEquivalent(k + 1) != 0) {
                                for (int j = 0; j < game.getBuildingInfos().size; j++) {
                                    if (bi.getBuildingEquivalent(k + 1) == game.getBuildingInfos().get(j).getRunningNumber()) {
                                        bi.setBuildingEquivalent(k + 1, j + 1);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                    for (int i = 0; i < game.getBuildingInfos().size; i++) {
                        BuildingInfo bi = game.getBuildingInfos().get(i);
                        bi.setRunningNumber(i + 1);
                    }
                }
                show();
            }
        });
        mainButtonTable.add(buttonUpdate).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        TextButton buttonSave = new TextButton("Save", styleSmall);
        buttonSave.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                saveBuildingInfosToFile();
            }
        });
        mainButtonTable.add(buttonSave).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        TextButton buttonBack = new TextButton(StringDB.getString("BTN_BACK", true), styleSmall);
        buttonBack.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                ((ResourceEditor) game.getScreen()).showMainMenu();
            }
        });
        mainButtonTable.add(buttonBack).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceLeft(GameConstants.wToRelative(5)).align(Align.right).expand();
        mainButtonTable.setVisible(true);
    }

    public boolean isVisible() {
        return visible;
    }
}