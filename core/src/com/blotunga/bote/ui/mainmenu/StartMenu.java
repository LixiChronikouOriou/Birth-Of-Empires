package com.blotunga.bote.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.ui.screens.MainMenu;
import com.blotunga.bote.utils.DynamicTextureManager;
import com.blotunga.bote.utils.ui.LongPressTextTooltip;
import com.blotunga.bote.utils.ui.LongPressTextTooltip.TextTooltipStyle;

public class StartMenu {
    private final Array<TextButton> buttonArray;
    private Skin skin;
    private ScreenManager game;
    private Table table;

    public StartMenu(ScreenManager manager, Stage stage, Skin skin) {
        this.game = manager;
        this.skin = skin;
        buttonArray = new Array<TextButton>();
        table = new Table();
        table.align(Align.top);
        Rectangle rect = GameConstants.coordsToRelative(0, 665, 1440, 665);
        table.setBounds(rect.x, rect.y, rect.width, rect.height);
        stage.addActor(table);
    }

    public void show() {
        table.clear();
        for (int i = 0; i < MainMenuButtonType.values().length; i++) {
            MainMenuButtonType bt = MainMenuButtonType.values()[i];
            TextButton tb = new TextButton(StringDB.getString(bt.getName()), skin);

            LabelStyle ls = new LabelStyle(game.getScaledFont(), Color.BLACK);
            Pixmap toolpixmap = new Pixmap(32, 32, Format.RGBA8888);
            toolpixmap.setColor(Color.YELLOW);
            toolpixmap.fill();
            TextureRegion toolTex = new TextureRegion(new Texture(toolpixmap));
            DynamicTextureManager.register(toolTex, toolpixmap);
            TextTooltipStyle style = new TextTooltipStyle(ls, new TextureRegionDrawable(toolTex));
            LongPressTextTooltip tp = new LongPressTextTooltip(StringDB.getString(bt.getTooltip()), style);
            tp.setInstant(true);
            tb.addListener(tp.getListener());

            tb.setUserObject(MainMenuButtonType.values()[i]);
            tb.addListener(new ActorGestureListener() {
                @Override
                public boolean longPress(Actor actor, float x, float y) {
                    return true;
                }

                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    MainMenuButtonType type = (MainMenuButtonType) event.getListenerActor().getUserObject();
                    if (type == MainMenuButtonType.BTN_EXIT) {
                        Gdx.app.exit();
                    }
                    if (type == MainMenuButtonType.BTN_NEW_GAME) {
                        ((MainMenu) game.getScreen()).showRaceSelection();
                    }
                    if (type == MainMenuButtonType.BTN_LOAD_GAME) {
                        ((MainMenu) game.getScreen()).showLoadMenu();
                    }
                    if (type == MainMenuButtonType.BTN_CREDITS) {
                        ((MainMenu) game.getScreen()).showCreditsMenu();
                    }
                }
            });

            buttonArray.add(tb);
            table.add(tb).width(Gdx.graphics.getWidth() / 4.3f).height(Gdx.graphics.getHeight() / 14.4f)
                    .pad(Gdx.graphics.getHeight() / 14.4f);
            table.row();
        }
        table.setVisible(true);
    }

    public void hide() {
        table.setVisible(false);
    }
}
