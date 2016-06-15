package com.blotunga.bote.ui.mainmenu;

import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.ui.screens.MainMenu;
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
            TextTooltipStyle style = new TextTooltipStyle(ls, game.getScreen().getTintedDrawable(GameConstants.UI_BG_SIMPLE, Color.YELLOW));
            LongPressTextTooltip tp = new LongPressTextTooltip(StringDB.getString(bt.getTooltip()), style);
            tp.setInstant(true);
            tb.addListener(tp.getListener());

            tb.setUserObject(MainMenuButtonType.values()[i]);
            tb.addListener(new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    MainMenuButtonType type = (MainMenuButtonType) event.getListenerActor().getUserObject();
                    switch(type) {
                        case BTN_EXIT:
                            Gdx.app.exit();
                            break;
                        case BTN_NEW_GAME:
                            ((MainMenu) game.getScreen()).showRaceSelection();
                            break;
                        case BTN_LOAD_GAME:
                            ((MainMenu) game.getScreen()).showLoadMenu();
                            break;
                        case BTN_CREDITS:
                            ((MainMenu) game.getScreen()).showCreditsMenu();
                            break;
                        case BTN_ACHIEVEMENTS:
                            if (Gdx.app.getType() == ApplicationType.Android && game.getGoogleApiIntegration().isConnected())
                                game.getGoogleApiIntegration().showAchievements();
                            else
                                ((MainMenu) game.getScreen()).showAchievementMenu();
                            break;
                    }
                }
            });

            buttonArray.add(tb);
            float buttonHeight = Gdx.graphics.getHeight() / 2.5f / MainMenuButtonType.values().length;
            table.add(tb).width(Gdx.graphics.getWidth() / 4.3f).height(buttonHeight).pad(buttonHeight/2);
            table.row();
        }
        table.setVisible(true);
    }

    public void hide() {
        table.setVisible(false);
    }
}
