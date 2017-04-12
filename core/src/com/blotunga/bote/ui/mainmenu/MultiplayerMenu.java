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

public class MultiplayerMenu  implements Disposable {
    enum MultiplayerMenuButtonType {
        BTN_HOST("CREATEGAME", "CREATEGAMETT"),
        BTN_CLIENT("JOINGAME", "JOINGAMETT");

        private String name;
        private String tooltip;

        MultiplayerMenuButtonType(String name, String tooltip) {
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

    private enum MenuState {
        SHOW_OPTION,
        HOST_GAME,
        JOIN_GAME,
    }

    private ScreenManager manager;
    private Stage stage;
    private Skin skin;
    private TextButton backBtn;
    private Table uiTable;
    private MenuState state;

    public MultiplayerMenu(ScreenManager screenManager, Stage stage, Skin skin) {
        manager = screenManager;
        this.stage = stage;
        this.skin = skin;

        uiTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(30, 650, 1380, 600);
        uiTable.setBounds(rect.x, rect.y, rect.width, rect.height);
        uiTable.align(Align.topLeft);
        stage.addActor(uiTable);
        uiTable.debugAll();

        backBtn = new TextButton(StringDB.getString("BTN_BACK", true), skin);
        backBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                switch (state) {
                    default:
                        ((MainMenu) manager.getScreen()).showMainMenu();
                        break;
                }
            }
        });

        state = MenuState.SHOW_OPTION;
    }

    public void show() {
        float buttonWidth = GameConstants.wToRelative(250);
        float buttonHeight = GameConstants.hToRelative(50);
        float buttonPad = GameConstants.hToRelative(30);
        uiTable.clear();
        Table table = new Table();
        if (state == MenuState.SHOW_OPTION) {
            for (int i = 0; i < MultiplayerMenuButtonType.values().length; i++) {
                MultiplayerMenuButtonType bt = MultiplayerMenuButtonType.values()[i];
                TextButton tb = new TextButton(StringDB.getString(bt.getName()), skin);
                tb.setName(bt.getName());
                LabelStyle ls = new LabelStyle(manager.getScaledFont(), Color.WHITE);
                Drawable dr = manager.getScreen().getTintedDrawable(GameConstants.UI_BG_SIMPLE, Color.DARK_GRAY);
                dr.setMinHeight(manager.getScaledFont().getLineHeight());
                TextTooltipStyle style = new TextTooltipStyle(ls, dr);
                if(Gdx.app.getType() == ApplicationType.Android) {
                    LongPressTextTooltip tp = new LongPressTextTooltip(StringDB.getString(bt.getTooltip()), style);
                    tp.setInstant(true);
                    tb.addListener(tp.getListener());
                } else {
                    TextTooltip tp = new TextTooltip(StringDB.getString(bt.getTooltip()), style);
                    tb.addListener(tp);
                }

                tb.addListener(new ActorGestureListener() {
                    @Override
                    public void tap(InputEvent event, float x, float y, int count, int button) {
                        //TODO:
                    }
                });
                table.add(tb).width(buttonWidth).height(buttonHeight).spaceBottom(buttonPad);
                table.row();
            }
        }
        uiTable.add(table).height(uiTable.getHeight() - buttonHeight).width(uiTable.getWidth());
        uiTable.row();
        uiTable.add(backBtn).width(buttonWidth).height(buttonHeight);
        uiTable.setVisible(true);
    }

    public void hide() {
        uiTable.setVisible(false);
    }

    @Override
    public void dispose() {
        // TODO Auto-generated method stub
        
    }
}
