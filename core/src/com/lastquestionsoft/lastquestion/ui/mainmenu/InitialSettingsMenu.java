package com.lastquestionsoft.lastquestion.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Disposable;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.races.Major;

public class InitialSettingsMenu implements Disposable {
	private Skin skin;
	private TextButton backBtn;
	private TextButton contBtn;

	public InitialSettingsMenu(final ScreenManager manager, Stage stage) {
		skin = new Skin();
		Major playerRace = manager.getRaceController().getPlayerRace();
		manager.getAssetManager().load("graphics/ui/" + playerRace.getPrefix() + "ui.pack", TextureAtlas.class);
		TextureParameter param = new TextureParameter();
		param.genMipMaps = true;
		param.minFilter = TextureFilter.MipMapLinearLinear;
		param.magFilter = TextureFilter.Linear;
		manager.getAssetManager().load("graphics/ui/line.png", Texture.class, param);
		manager.getAssetManager().finishLoading();

        BitmapFont mediumFont = manager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 50);
        mediumFont.setFixedWidthGlyphs("1234567890");
        mediumFont.setUseIntegerPositions(true);
        skin.add("mediumFont", mediumFont, BitmapFont.class);

        TextureAtlas buttonAtlas = manager.getAssetManager().get("graphics/ui/" + playerRace.getPrefix() + "ui.pack");
        if(!skin.has("button_small", Sprite.class)) {
        	TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "button_small"));
        	buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        	skin.add("button_small", new Sprite(buttonTex));
        }
        if(!skin.has("buttonminus", Sprite.class)) {
			TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonminus"));
	        buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
	        skin.add("buttonminus", new Sprite(buttonTex));
	        buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonminusa"));
	        buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
	        skin.add("buttonminusa", new Sprite(buttonTex));
        }
        if(!skin.has("buttonplus", Sprite.class)) {
			TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonplus"));
	        buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
	        skin.add("buttonplus", new Sprite(buttonTex));
	        buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonplusa"));
	        buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
	        skin.add("buttonplusa", new Sprite(buttonTex));
        }

        TextButtonStyle styleSmall;
        if(!skin.has("small-buttons", TextButtonStyle.class)) {
        	styleSmall = new TextButtonStyle();
	        styleSmall.font = skin.getFont("mediumFont");
	        styleSmall.fontColor = playerRace.getRaceDesign().clrSmallBtn;
	        styleSmall.disabledFontColor = Color.DARK_GRAY;
	        styleSmall.up = skin.getDrawable("button_small");
	        styleSmall.down = skin.newDrawable("button_small", Color.LIGHT_GRAY);
	        styleSmall.over = skin.newDrawable("button_small");
	        styleSmall.disabled = skin.newDrawable("button_small", Color.DARK_GRAY);
	        skin.add("small-buttons", styleSmall);
        } else
        	styleSmall = skin.get("small-buttons", TextButtonStyle.class);

        Rectangle rect = GameConstants.coordsToRelative(1250, 40, 150, 30);
        contBtn = new TextButton("Continue", styleSmall);
        contBtn.setBounds(rect.x, rect.y, rect.width, rect.height);
        contBtn.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
				manager.showScreen(LoadingScreen.class, true);
			}
        });
        stage.addActor(contBtn);

        rect = GameConstants.coordsToRelative(40, 40, 150, 30);
        backBtn = new TextButton("Back", styleSmall);
        backBtn.setBounds(rect.x, rect.y, rect.width, rect.height);
        backBtn.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
				manager.getScreen().hide();
				((MainMenu)manager.getScreen()).showRaceSelection();
			}
        });
        stage.addActor(backBtn);
	}
	public void show() {
		contBtn.setVisible(true);
		backBtn.setVisible(true);
	}
	public void hide() {
		contBtn.setVisible(false);
		backBtn.setVisible(false);
	}
	@Override
	public void dispose() {
		skin.remove("mediumFont", BitmapFont.class);
		skin.dispose();
	}
}
