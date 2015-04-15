package com.lastquestionsoft.lastquestion.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Filter;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GalaxyShapes;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.utils.DynamicTextureManager;
import com.lastquestionsoft.lastquestion.utils.ShapeReader;

public class InitialSettingsMenu implements Disposable {
	private ScreenManager manager;
	private Skin skin;
	private TextButton backBtn;
	private TextButton contBtn;
	private Image galaxyDemo;
	private Pixmap galaxyPixmap;
	private TextureRegion galaxyTex;
	private Table galaxyShapeSelector;
	private GamePreferences oldPref;

	public InitialSettingsMenu(final ScreenManager manager, Stage stage) {
		this.manager = manager;
		skin = new Skin(Gdx.files.internal("graphics/ui/uiskin.json")); //can't use the one in the assetManager because we might go under with it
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

        BitmapFont normalFont = manager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 45);
		normalFont.setFixedWidthGlyphs("1234567890");
		normalFont.setUseIntegerPositions(true);
        skin.add("normalFont", normalFont, BitmapFont.class);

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
				if(oldPref != null) {
					manager.setGamePreferences(new GamePreferences(oldPref));
					oldPref = null;
				}
				manager.getScreen().hide();
				((MainMenu)manager.getScreen()).showRaceSelection();
			}
        });
        stage.addActor(backBtn);

        galaxyDemo = new Image();
        rect = GameConstants.coordsToRelative(40, 660, 300, 200);
        galaxyDemo.setBounds(rect.x, rect.y, rect.width, rect.height);
        galaxyPixmap = new Pixmap(300, 200, Format.RGBA8888);
        galaxyPixmap.setColor(new Color(0.1f, 0.1f, 0.1f, 1.0f));
        galaxyPixmap.fill();
        galaxyTex = new TextureRegion(new Texture(galaxyPixmap));
        galaxyDemo.setDrawable(new TextureRegionDrawable(galaxyTex));
        DynamicTextureManager.register(galaxyDemo, galaxyPixmap);
        stage.addActor(galaxyDemo);
        galaxyDemo.setVisible(false);

        galaxyShapeSelector = new Table();
        galaxyShapeSelector.setSkin(skin);
        rect = GameConstants.coordsToRelative(350, 660, 150, 55);
        galaxyShapeSelector.setBounds(rect.x, rect.y, rect.width, rect.height);
        galaxyShapeSelector.add("Select galaxy shape", "normalFont", Color.WHITE).height(GameConstants.hToRelative(25));
        galaxyShapeSelector.row();
        TextButton galaxyShapSelectBtn = new TextButton(manager.getGamePreferences().generateFromShape.getName(), styleSmall);
        galaxyShapeSelector.add(galaxyShapSelectBtn).height(GameConstants.hToRelative(30));
        galaxyShapSelectBtn.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
				int i = manager.getGamePreferences().generateFromShape.ordinal();
				if(i < GalaxyShapes.values().length - 1)
					i++;
				else
					i = 0;
				manager.getGamePreferences().generateFromShape = GalaxyShapes.values()[i];
				TextButton btn = (TextButton)event.getListenerActor();
				btn.setText(manager.getGamePreferences().generateFromShape.getName());
				show();
			}
        });
        stage.addActor(galaxyShapeSelector);
        galaxyShapeSelector.setVisible(false);
	}
	public void show() {
		oldPref = new GamePreferences(manager.getGamePreferences());
		contBtn.setVisible(true);
		backBtn.setVisible(true);
		galaxyDemo.setVisible(true);
		galaxyShapeSelector.setVisible(true);
		drawGalaxy();
	}
	public void hide() {
		contBtn.setVisible(false);
		backBtn.setVisible(false);
		galaxyDemo.setVisible(false);
		galaxyShapeSelector.setVisible(false);
	}
	private void drawGalaxy() {
		int[][] shape = new int[manager.getGridSizeX()][manager.getGridSizeY()];
		if(!manager.getGamePreferences().generateFromShape.getImage().equals("")){
			shape = ShapeReader.getShapeFromFile("graphics/galaxy/shapes/" + manager.getGamePreferences().generateFromShape.getImage() + ".png", manager);
		} else
			for(int j = 0; j < manager.getGridSizeY(); j++)
				for(int i = 0; i < manager.getGridSizeX(); i++)
					shape[i][j] = 1;

		int density = manager.getGamePreferences().starDensity;
		if(!manager.getGamePreferences().generateFromShape.getImage().equals(""))
			density = Math.min(density * 2, 100);
		int multiX = (int) (GameConstants.wToRelative(10) * 30/manager.getGridSizeX());
		int multiY = (int) (GameConstants.hToRelative(10) * 20/manager.getGridSizeY());
		int radius = Math.min(multiX, multiY) / 4;
		galaxyPixmap.dispose();
		DynamicTextureManager.unregister(galaxyDemo);
		galaxyPixmap = new Pixmap(manager.getGridSizeX() * multiX, manager.getGridSizeY() * multiY, Format.RGBA8888);
		Pixmap.setFilter(Filter.BiLinear);
		galaxyPixmap.setColor(new Color(0.1f, 0.1f, 0.1f, 1.0f));
		galaxyPixmap.fill();

		Color colors[] = {Color.BLUE, Color.GREEN, Color.ORANGE, Color.RED, Color.MAGENTA, Color.WHITE, Color.YELLOW };
		for(int y = 0; y < manager.getGridSizeY(); y++)
			for(int x = 0; x < manager.getGridSizeX(); x++)
				if((int)(Math.random()*100) >= (100 - density) && shape[x][y] == 1) {
					galaxyPixmap.setColor(colors[(int)(Math.random() * colors.length)]);
					galaxyPixmap.fillCircle(x * multiX + multiX/2, y * multiY + multiY / 2, radius);
				}
        galaxyTex = new TextureRegion(new Texture(galaxyPixmap));
        galaxyDemo.setDrawable(new TextureRegionDrawable(galaxyTex));
        DynamicTextureManager.register(galaxyDemo, galaxyPixmap);
	}
	@Override
	public void dispose() {
		DynamicTextureManager.unregister(galaxyDemo);
		galaxyPixmap.dispose();
		skin.remove("normalFont", BitmapFont.class);
		skin.remove("mediumFont", BitmapFont.class);
		skin.dispose();
	}
}
