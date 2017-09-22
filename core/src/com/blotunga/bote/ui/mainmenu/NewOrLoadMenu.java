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

package com.blotunga.bote.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextTooltip;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextTooltip.TextTooltipStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.ui.screens.MainMenu;
import com.blotunga.bote.utils.ui.LongPressTextTooltip;

public class NewOrLoadMenu implements Disposable {
    enum NewOrLoadMenuButtonType {
        BTN_NEW("NEWGAME", "NEWGAMETT"),
        BTN_LOAD("LOADGAME", "LOADGAMETT");

        private String name;
        private String tooltip;

        NewOrLoadMenuButtonType(String name, String tooltip) {
            this.name = name;
            this.tooltip = tooltip;
        }

        public String getName() {
            return name;
        }

        public String getTooltip() {
            return tooltip;
        }
    }

    private ScreenManager manager;
    private Skin skin;
    private Table uiTable;
    private float buttonWidth = GameConstants.wToRelative(250);
    private float buttonHeight = GameConstants.hToRelative(50);
    private float buttonPad = GameConstants.hToRelative(30);
    private TextButton backBtn;

    public NewOrLoadMenu(ScreenManager screenManager, Stage stage, Skin skin) {
        manager = screenManager;
        this.skin = skin;

        uiTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(30, 650, 1380, 600);
        uiTable.setBounds(rect.x, rect.y, rect.width, rect.height);
        uiTable.align(Align.center);
        stage.addActor(uiTable);

        backBtn = new TextButton(StringDB.getString("BTN_BACK", true), skin);
        backBtn.setBounds(rect.x, rect.y, rect.width, rect.height);
        backBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                if (manager.getMultiPlayerManager().isMultiPlayer())
                    ((MainMenu) manager.getScreen()).showMultiplayerMenu();
                else
                    ((MainMenu) manager.getScreen()).showMainMenu();
            }
        });
    }

    public void show() {
        backBtn.setVisible(true);
        manager.setSaveSeed(true);
        uiTable.clear();

        Table table = new Table();
        Drawable dr = manager.getScreen().getTintedDrawable(GameConstants.UI_BG_SIMPLE, Color.DARK_GRAY);
        dr.setMinHeight(manager.getScaledFont().getLineHeight());

        for (int i = 0; i < NewOrLoadMenuButtonType.values().length; i++) {
            NewOrLoadMenuButtonType bt = NewOrLoadMenuButtonType.values()[i];
            TextButton tb = new TextButton(StringDB.getString(bt.getName(), true), skin);

            LabelStyle ls = new LabelStyle(manager.getScaledFont(), Color.WHITE);
            TextTooltipStyle style = new TextTooltipStyle(ls, dr);
            if(Gdx.app.getType() == ApplicationType.Android) {
                LongPressTextTooltip tp = new LongPressTextTooltip(StringDB.getString(bt.getTooltip()), style);
                tp.setInstant(true);
                tb.addListener(tp.getListener());
            } else {
                TextTooltip tp = new TextTooltip(StringDB.getString(bt.getTooltip()), style);
                tb.addListener(tp);
            }

            tb.setUserObject(NewOrLoadMenuButtonType.values()[i]);
            tb.addListener(new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    NewOrLoadMenuButtonType type = (NewOrLoadMenuButtonType) event.getListenerActor().getUserObject();
                    switch(type) {
                        case BTN_NEW:
                            ((MainMenu) manager.getScreen()).showRaceSelection();
                            break;
                        case BTN_LOAD:
                            ((MainMenu) manager.getScreen()).showLoadMenu();
                            break;
                        default:
                            break;
                    }
                }
            });

            table.add(tb).width(buttonWidth).height(buttonHeight).pad(buttonPad);
            table.row();
        }
        uiTable.add(table).height(uiTable.getHeight() - buttonHeight).width(uiTable.getWidth());
        uiTable.row();
        uiTable.add(backBtn).width(buttonWidth).height(buttonHeight);
        uiTable.setVisible(true);
    }

    public void hide() {
        backBtn.setVisible(false);
        uiTable.setVisible(false);
    }

    @Override
    public void dispose() {
    }
}
