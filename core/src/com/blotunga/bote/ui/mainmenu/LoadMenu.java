package com.blotunga.bote.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.ui.optionsview.LoadSaveWidget;
import com.blotunga.bote.ui.screens.MainMenu;

public class LoadMenu {
    private TextButtonStyle styleSmall;
    private LoadSaveWidget loader;
    private TextButton buttonBack;

    public LoadMenu(final ScreenManager manager, Stage stage, Skin skin) {
        skin = new Skin(Gdx.files.internal(GameConstants.UISKIN_PATH)); //can't use the one in the assetManager because we might go under with it

        BitmapFont normalFont = manager.getScaledFont();
        normalFont.setFixedWidthGlyphs("1234567890");
        normalFont.setUseIntegerPositions(true);
        skin.add("normalFont", normalFont, BitmapFont.class);

        TextureParameter param = new TextureParameter();
        param.genMipMaps = manager.getGameSettings().useMipMaps;
        param.minFilter = manager.getGameSettings().useMipMaps ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear;
        param.magFilter = TextureFilter.Linear;
        manager.getAssetManager().load("graphics/ui/line.png", Texture.class, param);
        manager.getAssetManager().load("graphics/ui/listselect.png", Texture.class, param);
        manager.getAssetManager().finishLoading();

        if (!skin.has("small-buttons", TextButtonStyle.class)) {
            styleSmall = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
            styleSmall.font = normalFont;
            skin.add("small-buttons", styleSmall);
        } else
            styleSmall = skin.get("small-buttons", TextButtonStyle.class);
        loader = new LoadSaveWidget(manager, stage, skin, GameConstants.wToRelative(100), 0, Color.YELLOW, Color.BLUE);

        Rectangle rect = GameConstants.coordsToRelative(50, 130, 150, 35);
        buttonBack = new TextButton(StringDB.getString("BTN_BACK", true), styleSmall);
        buttonBack.setBounds(rect.x, rect.y, rect.width, rect.height);
        buttonBack.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                ((MainMenu) manager.getScreen()).showMainMenu();
            }
        });
        stage.addActor(buttonBack);
        buttonBack.setVisible(false);
    }

    public void show() {
        buttonBack.setVisible(true);
        loader.show(false);
    }

    public void hide() {
        buttonBack.setVisible(false);
        loader.hide();
    }
}
