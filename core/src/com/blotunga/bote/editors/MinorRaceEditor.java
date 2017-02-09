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

import java.util.Arrays;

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
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ResearchType;
import com.blotunga.bote.constants.ResourceTypes;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.races.Minor;

public class MinorRaceEditor {
    private Skin skin;
    private ScreenManager game;
    private Stage stage;
    private ScrollPane minorScroller;
    private Table minorTable;
    private TextButtonStyle styleSmall;
    private TextureRegion selectTexture;
    private Color normalColor = Color.WHITE;
    private Color markColor = Color.CYAN;
    private Color oldColor;
    private Button minorSelection = null;
    private int selectedItem = -1;
    private Table minorInfoTable;
    private Array<Button> minorItems;
    private Minor selectedMinor;
    private String loadedTexture;
    private TextField minorFilter;
    private Table mainButtonTable;
    private boolean visible;
    private String selectedLanguage;
    private ArrayMap<String, ArrayMap<String, Minor>> localeMinorInfos;
    private Minor localeMinorInfo;

    public MinorRaceEditor(ScreenManager manager, Stage stage, Skin skin) {
        this.game = manager;
        this.skin = skin;
        this.stage = stage;

        selectedLanguage = GameConstants.getLocale().getLanguage();
        localeMinorInfos = new ArrayMap<String, ArrayMap<String, Minor>>();
//TODO:        for (String lang : GameConstants.getSupportedLanguages())
//            localeMinorInfos.put(lang, manager.readMinorInfosFromFile("/" + lang));
        localeMinorInfos.put("en", new ArrayMap<String, Minor>(game.getRaceController().getMinors()));
        localeMinorInfos.put("de", new ArrayMap<String, Minor>(game.getRaceController().getMinors()));

        minorTable = new Table();
        minorTable.align(Align.top);
        minorScroller = new ScrollPane(minorTable);
        minorScroller.setScrollingDisabled(true, false);
        stage.addActor(minorScroller);
        Rectangle rect = GameConstants.coordsToRelative(5, 770, 260, 725);
        minorScroller.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        minorTable.align(Align.topLeft);
        minorScroller.setVisible(false);

        minorFilter = new TextField("", skin);
        rect = GameConstants.coordsToRelative(5, 805, 260, 30);
        minorFilter.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        minorFilter.setTextFieldListener(new TextFieldListener() {
            @Override
            public void keyTyped(TextField textField, char c) {
                if (textField.isVisible()) {
                    for (int i = 0; i < game.getRaceController().getMinors().size; i++) {
                        Minor minor = game.getRaceController().getMinors().getValueAt(i);
                        if (minor.getName().toLowerCase().contains(textField.getText().toLowerCase())) {
                            selectedItem = i;
                            show();
                            break;
                        }
                    }
                }
            }
        });
        stage.addActor(minorFilter);

        mainButtonTable = new Table();
        mainButtonTable.align(Align.topLeft);
        rect = GameConstants.coordsToRelative(5, 40, 1430, 35);
        mainButtonTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(mainButtonTable);

        styleSmall = skin.get("small-buttons", TextButtonStyle.class);
        loadedTexture = "";
        selectTexture = manager.getUiTexture("listselect");

        minorInfoTable = new Table();
        rect = GameConstants.coordsToRelative(270, 805, 1130, 710);
        stage.addActor(minorInfoTable);
        minorInfoTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        minorInfoTable.align(Align.topLeft);
        minorInfoTable.setVisible(false);

        minorItems = new Array<Button>();
        stage.setKeyboardFocus(minorTable);

        visible = false;
    }

    protected void saveminorInfosToFile() {
        String pathPrefix = Gdx.files.getLocalStoragePath();
        FileHandle statHandle = Gdx.files.absolute(pathPrefix + "/data/minors/minorstatlist.txt");
        FileHandle defaultInfoHandle = Gdx.files.absolute(pathPrefix + "/data/minors/minorinfolist.txt");
        int numLangs = GameConstants.getSupportedLanguages().length;
        FileHandle[] langSpecificHandle = new FileHandle[numLangs];
        for (int i = 0; i < numLangs; i++) {
            String lng = GameConstants.getSupportedLanguages()[i];
            if (lng.equals("en"))
                langSpecificHandle[i] = defaultInfoHandle;
            else
                langSpecificHandle[i] = Gdx.files.absolute(pathPrefix + "/data/" + lng + "/minors/minorinfolist.txt");
        }
        String statOut = "";
        String[] infoOut = new String[numLangs];
        Arrays.fill(infoOut, "");
        for (int i = 0; i < game.getRaceController().getMinors().size; i++) {
            //TODO:
        }
        statHandle.writeString(statOut, false, "ISO-8859-1");
        for (int j = 0; j < numLangs; j++)
            langSpecificHandle[j].writeString(infoOut[j], false,
                    GameConstants.getCharset(GameConstants.getSupportedLanguages()[j]));
    }

    public void show() {
        visible = true;
        show(true, true);
    }

    public void show(boolean resetSelectedminor, boolean resetminorTable) {
        if (resetminorTable) {
            minorItems.clear();
            minorTable.clear();
            minorTable.addListener(new InputListener() {
                @Override
                public boolean keyDown(InputEvent event, final int keycode) {
                    Button b = minorItems.get(selectedItem);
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
                            selectedItem = minorItems.size - 1;
                            break;
                        case Keys.PAGE_DOWN:
                            selectedItem += minorScroller.getScrollHeight() / b.getHeight();
                            break;
                        case Keys.PAGE_UP:
                            selectedItem -= minorScroller.getScrollHeight() / b.getHeight();
                            break;
                    }

                    if (MinorRaceEditor.this.isVisible()) {
                        if (selectedItem >= minorItems.size)
                            selectedItem = minorItems.size - 1;
                        if (selectedItem < 0)
                            selectedItem = 0;

                        b = minorItems.get(selectedItem);
                        markminorListSelected(b);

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
                                            minorTable.fire(event);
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

            for (int i = 0; i < localeMinorInfos.get(selectedLanguage).size; i++) {
                Minor lminor = localeMinorInfos.get(selectedLanguage).getValueAt(i);
                Minor minor = game.getRaceController().getMinors().getValueAt(i);
                Button.ButtonStyle bs = new Button.ButtonStyle();
                Button button = new Button(bs);
                Color color = normalColor;
                Label l = new Label(lminor.getName(), skin, "mediumFont", Color.WHITE);
                l.setColor(color);
                l.setUserObject(new Integer(i));
                l.setEllipsis(true);
                button.add(l).width(minorScroller.getWidth());
                button.setUserObject(l);
                ActorGestureListener gestureListener = new ActorGestureListener() {
                    @Override
                    public void tap(InputEvent event, float x, float y, int count, int button) {
                        Button b = (Button) event.getListenerActor();
                        markminorListSelected(b);
                        selectedItem = getIndex(b);
                        show(true, false);
                        stage.setKeyboardFocus(minorTable);
                    }
                };
                button.addListener(gestureListener);

                if (lminor.getName().toLowerCase().contains(minorFilter.getText().toLowerCase())) {
                    minorTable.add(button).align(Align.left);
                    minorItems.add(button);
                    minorTable.row();
                }
            }
        }
        minorScroller.setVisible(true);
        minorFilter.setVisible(true);
        drawMainButtonTable();

        Button btn = null;
        if (selectedItem != -1) {
            for (Button b : minorItems) {
                if (selectedItem == getIndex(b)) {
                    btn = b;
                }
            }
        }
        if (btn == null) {
            if (minorItems.size > 0) {
                btn = minorItems.get(0);
                selectedItem = getIndex(btn);
            }
        }

        showminorInfo(resetSelectedminor);
        stage.draw();

        if (btn != null)
            markminorListSelected(btn);
    }

    private void showminorInfo(boolean resetSelectedminor) {
        if (selectedItem != -1) {
            if (resetSelectedminor) {
                //FIXME: create copy constructors
                selectedMinor = game.getRaceController().getMinors().getValueAt(selectedItem);
                localeMinorInfo = localeMinorInfos.get(selectedLanguage).getValueAt(selectedItem);
            }
            Minor minor = selectedMinor;
            drawMinorInfo(minor);
            minorInfoTable.setVisible(true);
        }
    }

    private void drawMinorInfo(Minor minor) {
        TextFieldFilter numberFilter = new TextFieldFilter() {
            @Override
            public boolean acceptChar(TextField textField, char c) {
                return Character.isDigit(c) || c == '-';
            }
        };
        minorInfoTable.clear();
        Table table = new Table();
        Table container = new Table();
        TextField tf = new TextField(localeMinorInfo.getName(), skin);
        tf.setName("RACE_NAME");
        container.add(tf).width(GameConstants.wToRelative(200));
        container.row();
        loadedTexture = "graphics/races/" + minor.getGraphicFileName() + ".jpg";
        Image image = new Image(game.loadTextureImmediate(loadedTexture));
        image.addListener(new ActorGestureListener() {
            public void tap(InputEvent event, float x, float y, int count, int button) {
                if (count > 1) {
                    final TextField tf = new TextField(selectedMinor.getGraphicFileName(), skin);
                    Dialog dialog = new Dialog("Change minor image:", skin) {
                        protected void result(Object object) {
                            if ((Boolean) object) {
                                selectedMinor.setGraphicFileName(tf.getText());
                                MinorRaceEditor.this.show(false, false);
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
        container.add(image).width(GameConstants.wToRelative(140)).height(GameConstants.hToRelative(80))
                .spaceTop(GameConstants.hToRelative(5));
        table.add(container).width(GameConstants.wToRelative(200)).height(GameConstants.hToRelative(110));

        tf = new TextArea(localeMinorInfo.getDescription(), skin);
        tf.setName("DESCRIPTION");
        table.add(tf).width(GameConstants.wToRelative(920)).height(GameConstants.hToRelative(110))
                .spaceLeft(GameConstants.wToRelative(10));
        minorInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
        minorInfoTable.row();

        //TODO:
    }

    private void saveminorInfo() {
        Minor minor = selectedMinor;
        localeMinorInfo.setName(getTextFieldValue("TROOP_NAME"));
        localeMinorInfo.setDescription(getTextFieldValue("DESCRIPTION"));
    }

    private String getTextFieldValue(String name) {
        return ((TextField) minorInfoTable.findActor(name)).getText();
    }

    @SuppressWarnings("rawtypes")
    private Object getSelectBoxValue(String name) {
        return ((SelectBox) minorInfoTable.findActor(name)).getSelected();
    }

    @SuppressWarnings("unused")
    private boolean getCheckBoxValue(String name) {
        return ((CheckBox) minorInfoTable.findActor(name)).isChecked();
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

    @SuppressWarnings("unused")
    private int getIdFromStringWithName(String val) {
        int res = 0;
        if (!val.isEmpty())
            res = Integer.parseInt(val.split(": ")[0]);
        return res;
    }

    public void hide() {
        visible = false;
        minorFilter.setVisible(false);
        minorScroller.setVisible(false);
        mainButtonTable.setVisible(false);
        minorInfoTable.setVisible(false);
    }

    private void markminorListSelected(Button b) {
        if (minorSelection != null) {
            minorSelection.getStyle().up = null;
            minorSelection.getStyle().down = null;
            ((Label) minorSelection.getUserObject()).setColor(oldColor);
            if (!loadedTexture.isEmpty() && game.getAssetManager().isLoaded(loadedTexture) && selectedItem != getIndex(b)) {
                game.getAssetManager().unload(loadedTexture);
                loadedTexture = "";
            }
        }
        if (b == null)
            b = minorSelection;
        Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        oldColor = new Color(((Label) b.getUserObject()).getColor());
        ((Label) b.getUserObject()).setColor(markColor);
        minorSelection = b;
        selectedItem = getIndex(b);
        float buttonPos = b.getHeight() * selectedItem;
        float scrollerHeight = minorScroller.getScrollHeight();
        float scrollerPos = minorScroller.getScrollY();
        if (buttonPos + b.getHeight() / 2 - scrollerPos < 0) {
            minorScroller.setScrollY(b.getHeight() * selectedItem - minorScroller.getScrollHeight() * 2);
        } else if (buttonPos + b.getHeight() / 2 - scrollerPos > scrollerHeight) {
            minorScroller.setScrollY(b.getHeight() * (selectedItem - minorScroller.getScrollHeight() / b.getHeight() + 1));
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
/*                Minor minor = new Minor();
                ti.setID(game.getMinorInfos().size);
                ti.setOwner("MAJOR1");
                game.getMinorInfos().add(ti);
                for (String lang : GameConstants.getSupportedLanguages())
                    localeMinorInfos.get(lang).add(ti);
                selectedItem = game.getMinorInfos().size - 1;*/
                //TODO:
                show();
            }
        });
        mainButtonTable.add(addBtn).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        TextButton copyBtn = new TextButton("Copy", styleSmall);
        copyBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                //TODO:
/*
                MinorInfo ti = new MinorInfo(game.getMinorInfos().get(selectedItem));
                ti.setID(game.getMinorInfos().size);
                game.getMinorInfos().add(ti);
                for (String lang : GameConstants.getSupportedLanguages()) {
                    MinorInfo localTi = new MinorInfo(localeMinorInfos.get(lang).get(selectedItem));
                    localTi.setID(ti.getID());
                    localeMinorInfos.get(lang).add(localTi);
                }
                selectedItem = game.getMinorInfos().size - 1;
                */
                show();
            }
        });
        mainButtonTable.add(copyBtn).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        TextButton removeBtn = new TextButton("Remove", styleSmall);
        removeBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                game.getRaceController().getMinors().removeIndex(selectedItem);
                for (String lang : GameConstants.getSupportedLanguages()) {
                    localeMinorInfos.get(lang).removeIndex(selectedItem);
                }
                //TODO:
/*
                for (String lang : GameConstants.getSupportedLanguages()) {
                    updateMinorInfos(localeMinorInfos.get(lang));
                }
                updateMinorInfos(game.getMinorInfos());*/
                show();
            }
        });
        mainButtonTable.add(removeBtn).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        TextButton buttonUpdate = new TextButton("Update", styleSmall);
        buttonUpdate.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                saveminorInfo();
                //TODO:
/*                int newIdx = selectedMinor.getID();
                game.getMinorInfos().removeIndex(selectedItem);
                MinorInfo ti = new MinorInfo(selectedMinorInfo);
                ti.setID(selectedItem);
                game.getMinorInfos().insert(newIdx != selectedItem ? newIdx : selectedItem, ti);
                localeMinorInfos.get(selectedLanguage).removeIndex(selectedItem);
                ti = new MinorInfo(localeMinorInfo);
                ti.setID(selectedItem);
                localeMinorInfos.get(selectedLanguage).insert(newIdx != selectedItem ? newIdx : selectedItem, ti);
                if (newIdx != selectedItem) {
                    for (String lang : GameConstants.getSupportedLanguages()) {
                        if(!lang.equals(selectedLanguage)) {
                            ti = localeMinorInfos.get(lang).removeIndex(selectedItem);
                            ti.setID(selectedItem );
                            localeMinorInfos.get(lang).insert(newIdx != selectedItem ? newIdx : selectedItem, ti);
                        }
                    }

                    for (String lang : GameConstants.getSupportedLanguages())
                            updateMinorInfos(localeMinorInfos.get(lang));
                    updateMinorInfos(game.getMinorInfos());
                }*/
                show();
            }
        });
        mainButtonTable.add(buttonUpdate).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        TextButton buttonSave = new TextButton("Save", styleSmall);
        buttonSave.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                saveminorInfosToFile();
            }
        });
        mainButtonTable.add(buttonSave).width(GameConstants.wToRelative(150)).height(GameConstants.hToRelative(35))
                .spaceRight(GameConstants.wToRelative(5));

        SelectBox<String> languageSelect = new SelectBox<String>(skin);
        languageSelect.setItems(GameConstants.getSupportedLanguages());
        languageSelect.setSelected(selectedLanguage);
        languageSelect.addListener(new ChangeListener() {
            @SuppressWarnings("unchecked")
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                selectedLanguage = ((SelectBox<String>) actor).getSelected();
                show();
            }
        });
        mainButtonTable.add(languageSelect).width(GameConstants.wToRelative(100)).height(GameConstants.hToRelative(35))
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