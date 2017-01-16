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
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.IntMap.Entry;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ResearchType;
import com.blotunga.bote.constants.ResourceTypes;
import com.blotunga.bote.constants.ShipRange;
import com.blotunga.bote.constants.ShipSize;
import com.blotunga.bote.constants.ShipSpecial;
import com.blotunga.bote.constants.ShipType;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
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
        rect = GameConstants.coordsToRelative(270, 805, 1130, 765);
        stage.addActor(buildingInfoTable);
        buildingInfoTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        buildingInfoTable.align(Align.topLeft);
        buildingInfoTable.setVisible(false);
        buildingItems = new Array<Button>();
        stage.setKeyboardFocus(buildingTable);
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
        TextFieldListener resourceChangeListener = new TextFieldListener() {
            @Override
            public void keyTyped(TextField textField, char c) {
                saveBuildingInfo();
            }
        };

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
            container.add(image).width(GameConstants.wToRelative(150));
            table.add(container).width(GameConstants.wToRelative(200)).height(GameConstants.hToRelative(110));

            tf = new TextArea(bi.getBuildingDescription(), skin);
            tf.setName("DESCRIPTION");
            table.add(tf).width(GameConstants.wToRelative(920)).height(GameConstants.hToRelative(110))
                    .spaceLeft(GameConstants.wToRelative(10));
            buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
            buildingInfoTable.row();

            //TODO:
            /*            TextField tf = new TextField(si.getShipClass(), skin);
                        tf.setName("SHIPCLASS");
                        container.add(tf).width(GameConstants.wToRelative(200));
                        container.row();
                        loadedTexture = "graphics/ships/" + si.getShipImageName() + ".png";
                        Image image = new Image(game.loadTextureImmediate(loadedTexture));
                        image.addListener(new ActorGestureListener() {
                            public void tap(InputEvent event, float x, float y, int count, int button) {
                                if (count > 1) {
                                    final TextField tf = new TextField(selectedBuildingInfo.getShipImageName(), skin);
                                    Dialog dialog = new Dialog("Change ship image:", skin) {
                                        protected void result(Object object) {
                                            if ((Boolean) object) {
                                                game.getShipImageNames().put(selectedBuildingInfo.getID() - 10000, tf.getText());
                                                ShipEditor.this.show(false, false);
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
                        container.add(image).width(GameConstants.wToRelative(150));
                        table.add(container).width(GameConstants.wToRelative(200)).height(GameConstants.hToRelative(110));

                        tf = new TextArea(si.getDescription(), skin);
                        tf.setName("DESCRIPTION");
                        table.add(tf).width(GameConstants.wToRelative(920)).height(GameConstants.hToRelative(110))
                                .spaceLeft(GameConstants.wToRelative(10));
                        buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
                        buildingInfoTable.row();

                        //second row
                        table = new Table();
                        Label l = new Label("ID: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(35));

                        tf = new TextField((si.getID() - 10000) + "", skin);
                        tf.setName("SHIP_ID");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setMaxLength(3);
                        tf.setTextFieldListener(new TextFieldListener() {
                            @Override
                            public void keyTyped(TextField textField, char c) {
                                if (!textField.getText().isEmpty()) {
                                    int id = Integer.parseInt(textField.getText());
                                    if (id >= game.getShipInfos().size)
                                        textField.setText((game.getShipInfos().size - 1) + "");
                                }
                            }
                        });
                        table.add(tf).width(GameConstants.wToRelative(80)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Race: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(60));
                        Array<RaceInfo> races = new Array<BuildingEditor.RaceInfo>();
                        for (int i = 1; i <= 6; i++)
                            races.add(new RaceInfo(i, getRaceName(i)));
                        races.add(new RaceInfo(255, getRaceName(255)));
                        SelectBox<RaceInfo> shipRaceSelect = new SelectBox<RaceInfo>(skin);
                        shipRaceSelect.setItems(races);
                        shipRaceSelect.setSelected(races.get(races.indexOf(new RaceInfo(si.getRace(), getRaceName(si.getRace())), false)));
                        shipRaceSelect.setName("RACE");

                        table.add(shipRaceSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(180))
                                .spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Type: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(60));
                        SelectBox<ShipType> shipTypeSelect = new SelectBox<ShipType>(skin);
                        shipTypeSelect.setItems(ShipType.values());
                        shipTypeSelect.setSelected(si.getShipType());
                        shipTypeSelect.setName("TYPE");
                        table.add(shipTypeSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(180))
                                .spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Size: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(60));
                        SelectBox<ShipSize> shipSizeSelect = new SelectBox<ShipSize>(skin);
                        shipSizeSelect.setItems(ShipSize.values());
                        shipSizeSelect.setSelected(si.getSize());
                        shipSizeSelect.setName("SIZE");
                        table.add(shipSizeSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(130))
                                .spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Maneuverability: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(180));
                        Array<ManeuverAbility> manuvs = new Array<ShipEditor.ManeuverAbility>();
                        for (int i = 0; i < 10; i++)
                            manuvs.add(new ManeuverAbility(i));
                        SelectBox<ManeuverAbility> shipManeuverabilitySelect = new SelectBox<ManeuverAbility>(skin);
                        shipManeuverabilitySelect.setItems(manuvs);
                        shipManeuverabilitySelect.setSelected(manuvs.get(si.getManeuverabilty()));
                        shipManeuverabilitySelect.setName("MANEUVER");
                        table.add(shipManeuverabilitySelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(120))
                                .spaceRight(GameConstants.wToRelative(10));

                        buildingInfoTable.add(table).spaceBottom(GameConstants.wToRelative(5));
                        buildingInfoTable.row();

                        //third row
                        table = new Table();
                        for (int i = 0; i < ResearchType.UNIQUE.getType(); i++) {
                            ResearchType rt = ResearchType.fromIdx(i);
                            l = new Label(StringDB.getString(rt.getShortName()) + ": ", skin, "mediumFont", normalColor);
                            table.add(l).width(GameConstants.wToRelative(140));
                            tf = new TextField(si.getNeededTechLevel(rt) + "", skin);
                            tf.setName(rt.getKey());
                            tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                            tf.setMaxLength(3);
                            table.add(tf).width(GameConstants.wToRelative(40)).spaceRight(GameConstants.wToRelative(10));
                        }
                        buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
                        buildingInfoTable.row();

                        //fourth row
                        table = new Table();
                        for (int i = 0; i < ResourceTypes.FOOD.getType(); i++) {
                            ResourceTypes rt = ResourceTypes.fromResourceTypes(i);
                            l = new Label("Base " + StringDB.getString(rt.getName()) + ": ", skin, "mediumFont", normalColor);
                            l.setEllipsis(true);
                            table.add(l).width(GameConstants.wToRelative(120));
                            tf = new TextField(si.getNeededResourceBase(rt.getType()) + "", skin);
                            tf.setName(rt.getName() + "_BASE");
                            tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                            tf.setMaxLength(5);
                            tf.setTextFieldListener(resourceChangeListener);
                            if (i == ResourceTypes.DERITIUM.getType())
                                tf.setMaxLength(2);
                            table.add(tf).width(GameConstants.wToRelative(60)).spaceRight(GameConstants.wToRelative(10));
                        }
                        buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
                        buildingInfoTable.row();

                        //fifth row
                        table = new Table();
                        for (int i = 0; i < ResourceTypes.FOOD.getType(); i++) {
                            ResourceTypes rt = ResourceTypes.fromResourceTypes(i);
                            l = new Label(StringDB.getString(rt.getName()) + ": ", skin, "mediumFont", normalColor);
                            table.add(l).width(GameConstants.wToRelative(120));
                            l = new Label(si.getNeededResource(rt.getType()) + "", skin, "mediumFont", normalColor);
                            l.setName(rt.getName());
                            table.add(l).width(GameConstants.wToRelative(60)).spaceRight(GameConstants.wToRelative(10));
                        }
                        buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
                        buildingInfoTable.row();

                        //sixth row
                        table = new Table();

                        l = new Label("Base Industry: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(150));
                        tf = new TextField(si.getNeededIndustryBase() + "", skin);
                        tf.setName("INDUSTRY_BASE");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(6);
                        table.add(tf).width(GameConstants.wToRelative(60)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Industry: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(100));
                        l = new Label(si.getNeededIndustry() + "", skin, "mediumFont", normalColor);
                        l.setName("INDUSTRY");
                        table.add(l).width(GameConstants.wToRelative(65)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Only in: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(90));
                        tf = new TextField(si.getOnlyInSystem(), skin);
                        tf.setName("ONLY_IN");
                        table.add(tf).width(GameConstants.wToRelative(150)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Max shield: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(120));
                        tf = new TextField(si.getShield().getMaxShield() + "", skin);
                        tf.setName("MAX_SHIELD");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(6);
                        table.add(tf).width(GameConstants.wToRelative(60)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Shield type: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(120));
                        tf = new TextField(si.getShield().getShieldType() + "", skin);
                        tf.setName("SHIELD_TYPE");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(2);
                        table.add(tf).width(GameConstants.wToRelative(30)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Sh. regen.: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(110));
                        CheckBox shipRegenerativeShield = new CheckBox("", skin);
                        shipRegenerativeShield.setChecked(si.getShield().isRegenerative());
                        shipRegenerativeShield.setName("REGENERATIVE_SHIELD");
                        shipRegenerativeShield.addListener(new ChangeListener() {
                            @Override
                            public void changed(ChangeEvent event, Actor actor) {
                                saveShipInfo();
                            }
                        });
                        table.add(shipRegenerativeShield).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(15))
                                .spaceRight(GameConstants.wToRelative(10));

                        buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
                        buildingInfoTable.row();
                        //seventh row
                        table = new Table();

                        l = new Label("Base hull: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(100));
                        tf = new TextField(si.getHull().getBaseHull() + "", skin);
                        tf.setName("BASE_HULL");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(6);
                        table.add(tf).width(GameConstants.wToRelative(60)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Material: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(100));
                        Array<ResourceTypes> materials = new Array<ResourceTypes>();
                        materials.add(ResourceTypes.TITAN);
                        materials.add(ResourceTypes.DURANIUM);
                        materials.add(ResourceTypes.IRIDIUM);
                        SelectBox<ResourceTypes> shipHullMaterialSelect = new SelectBox<ResourceTypes>(skin);
                        shipHullMaterialSelect.setItems(materials);
                        shipHullMaterialSelect.setSelected(ResourceTypes.fromResourceTypes(si.getHull().getHullMaterial()));
                        shipHullMaterialSelect.setName("MATERIAL");
                        shipHullMaterialSelect.addListener(new ChangeListener() {
                            @Override
                            public void changed(ChangeEvent event, Actor actor) {
                                saveShipInfo();
                            }
                        });
                        table.add(shipHullMaterialSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(110))
                                .spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Doublehull: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(120));
                        CheckBox shipDoubleHullSelect = new CheckBox("", skin);
                        shipDoubleHullSelect.setChecked(si.getHull().isDoubleHull());
                        shipDoubleHullSelect.setName("DOUBLE_HULL");
                        shipDoubleHullSelect.addListener(new ChangeListener() {
                            @Override
                            public void changed(ChangeEvent event, Actor actor) {
                                saveShipInfo();
                            }
                        });
                        table.add(shipDoubleHullSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(15))
                                .spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Ablative: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(100));
                        CheckBox shipAblativeSelect = new CheckBox("", skin);
                        shipAblativeSelect.setChecked(si.getHull().isAblative());
                        shipAblativeSelect.setName("ABLATIVE_HULL");
                        shipAblativeSelect.addListener(new ChangeListener() {
                            @Override
                            public void changed(ChangeEvent event, Actor actor) {
                                saveShipInfo();
                            }
                        });
                        table.add(shipAblativeSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(15))
                                .spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Polarised: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(110));
                        CheckBox shipPolarisedSelect = new CheckBox("", skin);
                        shipPolarisedSelect.setChecked(si.getHull().isPolarisation());
                        shipPolarisedSelect.setName("POLARISED_HULL");
                        shipPolarisedSelect.addListener(new ChangeListener() {
                            @Override
                            public void changed(ChangeEvent event, Actor actor) {
                                saveShipInfo();
                            }
                        });
                        table.add(shipPolarisedSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(15))
                                .spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Speed: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(80));
                        tf = new TextField(si.getSpeed() + "", skin);
                        tf.setName("SPEED");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(1);
                        table.add(tf).width(GameConstants.wToRelative(20)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Range: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(70));
                        SelectBox<ShipRange> shipRangeSelect = new SelectBox<ShipRange>(skin);
                        shipRangeSelect.setItems(ShipRange.values());
                        shipRangeSelect.setSelected(si.getRange());
                        shipRangeSelect.setName("RANGE");
                        table.add(shipRangeSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(100))
                                .spaceRight(GameConstants.wToRelative(10));

                        buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
                        buildingInfoTable.row();
                        //eight row
                        table = new Table();

                        l = new Label("Scanpower: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(120));
                        tf = new TextField(si.getScanPower() + "", skin);
                        tf.setName("SCANPOWER");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(3);
                        table.add(tf).width(GameConstants.wToRelative(40)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Scanrange: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(120));
                        tf = new TextField(si.getScanRange() + "", skin);
                        tf.setName("SCANRANGE");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(1);
                        table.add(tf).width(GameConstants.wToRelative(20)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Stealth: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(90));
                        tf = new TextField(si.getStealthGrade() + "", skin);
                        tf.setName("STEALTH");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(1);
                        table.add(tf).width(GameConstants.wToRelative(20)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Storage: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(90));
                        tf = new TextField(si.getStorageRoom() + "", skin);
                        tf.setName("STORAGE");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(5);
                        table.add(tf).width(GameConstants.wToRelative(60)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Stationp.: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(100));
                        tf = new TextField(si.getStationBuildPoints() + "", skin);
                        tf.setName("STATIONPOINTS");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(1);
                        table.add(tf).width(GameConstants.wToRelative(20)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Colonyp.: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(100));
                        tf = new TextField(si.getColonizePoints() + "", skin);
                        tf.setName("COLONYPOINTS");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(1);
                        table.add(tf).width(GameConstants.wToRelative(20)).spaceRight(GameConstants.wToRelative(10));

                        l = new Label("Upkeep: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(90));
                        tf = new TextField(si.getMaintenanceCosts() + "", skin);
                        tf.setName("UPKEEP");
                        tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                        tf.setTextFieldListener(resourceChangeListener);
                        tf.setMaxLength(3);
                        table.add(tf).width(GameConstants.wToRelative(40)).spaceRight(GameConstants.wToRelative(10));

                        buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
                        buildingInfoTable.row();
                        //ninth row
                        table = new Table();
                        Array<String> sameClass = getShipsFromSameClassAndRace(si);
                        l = new Label("Obsoletes: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(100));
                        SelectBox<String> shipObsoletsSelect = new SelectBox<String>(skin);
                        shipObsoletsSelect.setItems(sameClass);
                        shipObsoletsSelect.setSelected(si.getObsoletesClassIdx() == -1 ? "" : game.getShipInfos().get(si.getObsoletesClassIdx()).getShipClass());
                        shipObsoletsSelect.setName("OBSOLETES");
                        table.add(shipObsoletsSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(200))
                                .spaceRight(GameConstants.wToRelative(10));

                        Array<ShipSpecial> specialsLeft = getShipSpecialsLeft(si, 0);
                        l = new Label("Special 1: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(100));
                        SelectBox<ShipSpecial> shipSpecial1Select = new SelectBox<ShipSpecial>(skin);
                        shipSpecial1Select.setItems(specialsLeft);
                        shipSpecial1Select.setSelected(si.getSpecial(0));
                        shipSpecial1Select.setName("SPECIAL1");
                        shipSpecial1Select.addListener(new ChangeListener() {
                            @SuppressWarnings("unchecked")
                            @Override
                            public void changed(ChangeEvent event, Actor actor) {
                                if (!changeLock) {
                                    changeLock = true;
                                    ShipSpecial special1 = (ShipSpecial) getSelectBoxValue("SPECIAL1");
                                    ShipSpecial special2 = (ShipSpecial) getSelectBoxValue("SPECIAL2");
                                    Array<ShipSpecial> specials = new Array<ShipSpecial>(ShipSpecial.values());
                                    if (special1 != ShipSpecial.NONE)
                                        specials.removeValue(special1, false);
                                    SelectBox<ShipSpecial> select = ((SelectBox<ShipSpecial>) buildingInfoTable.findActor("SPECIAL2"));
                                    select.clearItems();
                                    select.setItems(specials);
                                    select.setSelected(special2);
                                    changeLock = false;
                                }
                            }
                        });

                        table.add(shipSpecial1Select).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(200))
                                .spaceRight(GameConstants.wToRelative(10));

                        specialsLeft = getShipSpecialsLeft(si, 1);
                        l = new Label("Special 2: ", skin, "mediumFont", normalColor);
                        table.add(l).width(GameConstants.wToRelative(100));
                        SelectBox<ShipSpecial> shipSpecial2Select = new SelectBox<ShipSpecial>(skin);
                        shipSpecial2Select.setItems(specialsLeft);
                        shipSpecial2Select.setSelected(si.getSpecial(1));
                        shipSpecial2Select.setName("SPECIAL2");
                        shipSpecial2Select.addListener(new ChangeListener() {
                            @SuppressWarnings("unchecked")
                            @Override
                            public void changed(ChangeEvent event, Actor actor) {
                                if (!changeLock) {
                                    changeLock = true;
                                    ShipSpecial special1 = (ShipSpecial) getSelectBoxValue("SPECIAL1");
                                    ShipSpecial special2 = (ShipSpecial) getSelectBoxValue("SPECIAL2");
                                    Array<ShipSpecial> specials = new Array<ShipSpecial>(ShipSpecial.values());
                                    if (special2 != ShipSpecial.NONE)
                                        specials.removeValue(special2, false);
                                    SelectBox<ShipSpecial> select = ((SelectBox<ShipSpecial>) buildingInfoTable.findActor("SPECIAL1"));
                                    select.clearItems();
                                    select.setItems(specials);
                                    select.setSelected(special1);
                                    changeLock = false;
                                }
                            }
                        });
                        table.add(shipSpecial2Select).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(200))
                                .spaceRight(GameConstants.wToRelative(10));

                        buildingInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
                        buildingInfoTable.row();
                        //weapons
                        table = new Table();
                        buildingInfoTable.add(table).width(GameConstants.wToRelative(1130)).height(GameConstants.hToRelative(360));

                        Table bwtable = new Table(); //beams
                        bwtable.align(Align.topLeft);
                        table.add(bwtable).width(GameConstants.wToRelative(560)).spaceRight(GameConstants.wToRelative(10))
                                .height(GameConstants.hToRelative(360));

                        Table bwContainer = new Table();
                        bwContainer.align(Align.topLeft);
                        Table bwList = new Table();
                        bwList.align(Align.topLeft);
                        bwList.setName("BW_LIST");
                        ScrollPane beamScroller = new ScrollPane(bwList);
                        beamScroller.setScrollingDisabled(true, false);
                        bwContainer.add(beamScroller).width(GameConstants.wToRelative(345)).height(GameConstants.hToRelative(320));
                        bwContainer.row();

                        Table bwButtons = new Table();
                        TextButton buttonBwAdd = new TextButton("Add", styleSmall);
                        buttonBwAdd.addListener(new ActorGestureListener() {
                            @Override
                            public void tap(InputEvent event, float x, float y, int count, int button) {
                                BeamWeapons bw = new BeamWeapons();
                                bw.modifyBeamWeapon(1, 10, 1, "unnamed", false, false, 0, 10, 50, 1);
                                selectedBuildingInfo.getBeamWeapons().add(bw);
                                selectedBwItem = selectedBuildingInfo.getBeamWeapons().size - 1;
                                show(false, false);
                            }
                        });
                        bwButtons.add(buttonBwAdd).spaceRight(GameConstants.wToRelative(25)).height(GameConstants.hToRelative(35))
                                .width(GameConstants.wToRelative(130));

                        TextButton buttonBwDelete = new TextButton("Remove", styleSmall);
                        buttonBwDelete.addListener(new ActorGestureListener() {
                            @Override
                            public void tap(InputEvent event, float x, float y, int count, int button) {
                                if (selectedBuildingInfo.getBeamWeapons().size > 0 && selectedBwItem != -1) {
                                    selectedBuildingInfo.getBeamWeapons().removeIndex(selectedBwItem);
                                    updateResources();
                                    selectedBwItem--;
                                    if (selectedBuildingInfo.getBeamWeapons().size == 0)
                                        selectedBwItem = -1;
                                    show(false, false);
                                }
                            }
                        });
                        bwButtons.add(buttonBwDelete).height(GameConstants.hToRelative(35)).width(GameConstants.wToRelative(130));
                        bwContainer.add(bwButtons);

                        bwtable.add(bwContainer).width(GameConstants.wToRelative(345)).height(GameConstants.hToRelative(360))
                                .spaceRight(GameConstants.wToRelative(10));

                        Table bwInfo = new Table();
                        bwInfo.align(Align.topLeft);
                        bwInfo.setName("BW_INFO");
                        bwtable.add(bwInfo).width(GameConstants.wToRelative(205)).height(GameConstants.hToRelative(360));

                        populateBeamWeapons();

                        Table twtable = new Table();
                        twtable.align(Align.topLeft);
                        table.add(twtable).width(GameConstants.wToRelative(560)).spaceRight(GameConstants.wToRelative(10))
                                .height(GameConstants.hToRelative(360));

                        Table twContainer = new Table();
                        twContainer.align(Align.topLeft);
                        Table twList = new Table();
                        twList.align(Align.topLeft);
                        twList.setName("TW_LIST");
                        ScrollPane torpedoScroller = new ScrollPane(twList);
                        torpedoScroller.setScrollingDisabled(true, false);
                        twContainer.add(torpedoScroller).width(GameConstants.wToRelative(345)).height(GameConstants.hToRelative(320));
                        twContainer.row();

                        Table twButtons = new Table();
                        TextButton buttonTwAdd = new TextButton("Add", styleSmall);
                        buttonTwAdd.addListener(new ActorGestureListener() {
                            @Override
                            public void tap(InputEvent event, float x, float y, int count, int button) {
                                TorpedoWeapons tw = new TorpedoWeapons();
                                tw.modifyTorpedoWeapon(0, 1, 50, 1, "unnamed", false, 50);
                                selectedBuildingInfo.getTorpedoWeapons().add(tw);
                                selectedTwItem = selectedBuildingInfo.getTorpedoWeapons().size - 1;
                                show(false, false);
                            }
                        });
                        twButtons.add(buttonTwAdd).spaceRight(GameConstants.wToRelative(25)).height(GameConstants.hToRelative(35))
                                .width(GameConstants.wToRelative(130));

                        TextButton buttonTwDelete = new TextButton("Remove", styleSmall);
                        buttonTwDelete.addListener(new ActorGestureListener() {
                            @Override
                            public void tap(InputEvent event, float x, float y, int count, int button) {
                                if (selectedBuildingInfo.getTorpedoWeapons().size > 0 && selectedTwItem != -1) {
                                    selectedBuildingInfo.getTorpedoWeapons().removeIndex(selectedBwItem);
                                    updateResources();
                                    selectedTwItem--;
                                    if (selectedBuildingInfo.getTorpedoWeapons().size == 0)
                                        selectedTwItem = -1;
                                    show(false, false);
                                }
                            }
                        });
                        twButtons.add(buttonTwDelete).height(GameConstants.hToRelative(35)).width(GameConstants.wToRelative(130));
                        twContainer.add(twButtons);

                        twtable.add(twContainer).width(GameConstants.wToRelative(345)).height(GameConstants.hToRelative(360))
                                .spaceRight(GameConstants.wToRelative(10));

                        Table twInfo = new Table();
                        twInfo.align(Align.topLeft);
                        twInfo.setName("TW_INFO");
                        twtable.add(twInfo).width(GameConstants.wToRelative(205)).height(GameConstants.hToRelative(360));
                        populateTorpedoWeapons();
                        */
        }
        buildingInfoTable.setVisible(true);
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

    private void saveBuildingInfo() {
        //TODO:
        /*        ShipInfo si = selectedBuildingInfo;
                si.setID(parseIntDefault(getTextFieldValue("SHIP_ID")));
                si.setShipClass(getTextFieldValue("SHIPCLASS"));
                si.setDescription(getTextFieldValue("DESCRIPTION"));
                si.setRace(((RaceInfo) getSelectBoxValue("RACE")).getId());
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
                game.getBuildingInfos().removeIndex(selectedItem);
                game.getBuildingInfos().insert(newIdx != selectedItem ? newIdx : selectedItem, selectedBuildingInfo);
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