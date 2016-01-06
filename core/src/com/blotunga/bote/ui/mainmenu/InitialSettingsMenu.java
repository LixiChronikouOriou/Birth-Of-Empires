package com.blotunga.bote.ui.mainmenu;

import com.badlogic.gdx.Application.ApplicationType;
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
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.GamePreferences;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.Difficulties;
import com.blotunga.bote.constants.GalaxyShapes;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.VictoryType;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.races.starmap.ExpansionSpeed;
import com.blotunga.bote.ui.screens.MainMenu;
import com.blotunga.bote.utils.DynamicTextureManager;
import com.blotunga.bote.utils.PercentageWidget;
import com.blotunga.bote.utils.RandUtil;
import com.blotunga.bote.utils.ShapeReader;
import com.blotunga.bote.utils.ValueChangedEvent;

public class InitialSettingsMenu implements Disposable, ValueChangedEvent {
    private ScreenManager manager;
    private Skin skin;
    private TextButton backBtn;
    private TextButton contBtn;
    private Image galaxyDemo;
    private Pixmap galaxyPixmap;
    private TextureRegion galaxyTex;
    private Table galaxyShapeSelector;
    private GamePreferences oldPref;
    private Table galaxySizeSelector;
    private TextureRegion lineDrawable;
    private Table difficultyAndNeighborTable;
    private Table densitiesTable;
    private TextButtonStyle styleSmall;
    private Table victoryTable;

    public InitialSettingsMenu(final ScreenManager manager, Stage stage) {
        this.manager = manager;
        skin = new Skin(Gdx.files.internal(GameConstants.UISKIN_PATH)); //can't use the one in the assetManager because we might go under with it
        Major playerRace = manager.getRaceController().getPlayerRace();
        manager.getAssetManager().load("graphics/ui/" + playerRace.getPrefix() + "ui.pack", TextureAtlas.class);
        TextureParameter param = new TextureParameter();
        param.genMipMaps = manager.useMipMaps();
        param.minFilter = manager.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear;
        param.magFilter = TextureFilter.Linear;
        manager.getAssetManager().load("graphics/ui/line.png", Texture.class, param);
        manager.getAssetManager().finishLoading();
        lineDrawable = new TextureRegion(manager.getAssetManager().get("graphics/ui/line.png", Texture.class));

        BitmapFont mediumFont = manager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 50);
        mediumFont.setFixedWidthGlyphs("1234567890");
        mediumFont.setUseIntegerPositions(true);
        skin.add("mediumFont", mediumFont, BitmapFont.class);

        BitmapFont normalFont = manager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 45);
        normalFont.setFixedWidthGlyphs("1234567890");
        normalFont.setUseIntegerPositions(true);
        skin.add("normalFont", normalFont, BitmapFont.class);

        TextureAtlas buttonAtlas = manager.getAssetManager().get("graphics/ui/" + playerRace.getPrefix() + "ui.pack");
        if (!skin.has("button_small", Sprite.class)) {
            TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "button_small"));
            buttonTex.getTexture().setFilter(manager.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("button_small", new Sprite(buttonTex));
        }
        if (!skin.has("buttonminus", Sprite.class)) {
            TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonminus"));
            buttonTex.getTexture().setFilter(manager.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("buttonminus", new Sprite(buttonTex));
            buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonminusa"));
            buttonTex.getTexture().setFilter(manager.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("buttonminusa", new Sprite(buttonTex));
        }
        if (!skin.has("buttonplus", Sprite.class)) {
            TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonplus"));
            buttonTex.getTexture().setFilter(manager.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("buttonplus", new Sprite(buttonTex));
            buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "buttonplusa"));
            buttonTex.getTexture().setFilter(manager.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
            skin.add("buttonplusa", new Sprite(buttonTex));
        }

        if (!skin.has("small-buttons", TextButtonStyle.class)) {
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

        Rectangle rect = GameConstants.coordsToRelative(1150, 140, 150, 35);
        contBtn = new TextButton(StringDB.getString("BTN_NEXT", true), styleSmall);
        contBtn.setBounds(rect.x, rect.y, rect.width, rect.height);
        contBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                manager.createUniverse();
                manager.setView(ViewTypes.LOADING_SCREEN, true);
            }
        });
        stage.addActor(contBtn);

        rect = GameConstants.coordsToRelative(140, 140, 150, 35);
        backBtn = new TextButton(StringDB.getString("BTN_BACK", true), styleSmall);
        backBtn.setBounds(rect.x, rect.y, rect.width, rect.height);
        backBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                if (oldPref != null) {
                    manager.setGamePreferences(new GamePreferences(oldPref));
                    oldPref = null;
                }
                manager.getScreen().hide();
                ((MainMenu) manager.getScreen()).showRaceSelection();
            }
        });
        stage.addActor(backBtn);

        galaxyDemo = new Image();
        rect = GameConstants.coordsToRelative(40, 650, 420, 280);
        galaxyDemo.setBounds(rect.x, rect.y, rect.width, rect.height);
        galaxyPixmap = new Pixmap(300, 200, Format.RGBA8888);
        galaxyTex = new TextureRegion(new Texture(galaxyPixmap));
        galaxyDemo.setDrawable(new TextureRegionDrawable(galaxyTex));
        DynamicTextureManager.register(galaxyDemo, galaxyPixmap);
        stage.addActor(galaxyDemo);
        galaxyDemo.setVisible(false);

        int buttonWidth = (int) GameConstants.wToRelative(130);
        int buttonHeight = (int) GameConstants.hToRelative(35);
        galaxyShapeSelector = new Table();
        galaxyShapeSelector.setSkin(skin);
        rect = GameConstants.coordsToRelative(500, 660, 420, 60);
        galaxyShapeSelector.setBounds(rect.x, rect.y, rect.width, rect.height);
        float pad = GameConstants.wToRelative(50);
        galaxyShapeSelector.add(StringDB.getString("SELECT_GALAXY_SHAPE") + ":", "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25));
        galaxyShapeSelector.add(StringDB.getString("SELECT_EXPANSION_SPEED") + ":", "normalFont", Color.YELLOW)
                .height(GameConstants.hToRelative(25)).spaceLeft((int) pad);
        galaxyShapeSelector.row();
        TextButton galaxyShapSelectBtn = new TextButton(manager.getGamePreferences().generateFromShape.getName(),
                styleSmall);
        galaxyShapeSelector.add(galaxyShapSelectBtn).height(buttonHeight).width(buttonWidth);
        galaxyShapSelectBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                int i = manager.getGamePreferences().generateFromShape.ordinal();
                if (i < GalaxyShapes.values().length - 1)
                    i++;
                else
                    i = 0;
                manager.getGamePreferences().generateFromShape = GalaxyShapes.values()[i];
                TextButton btn = (TextButton) event.getListenerActor();
                btn.setText(manager.getGamePreferences().generateFromShape.getName());
                show();
            }
        });
        TextButton expansionSpeedBtn = new TextButton(manager.getGamePreferences().expansionSpeed.getName(), styleSmall);
        galaxyShapeSelector.add(expansionSpeedBtn).height(buttonHeight).width(buttonWidth).spaceLeft((int) pad);
        expansionSpeedBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                int i = manager.getGamePreferences().expansionSpeed.ordinal();
                if (i < ExpansionSpeed.values().length - 1)
                    i++;
                else
                    i = 0;
                manager.getGamePreferences().expansionSpeed = ExpansionSpeed.values()[i];
                TextButton btn = (TextButton) event.getListenerActor();
                btn.setText(manager.getGamePreferences().expansionSpeed.getName());
            }
        });
        stage.addActor(galaxyShapeSelector);
        galaxyShapeSelector.setVisible(false);

        galaxySizeSelector = new Table();
        galaxySizeSelector.setSkin(skin);
        rect = GameConstants.coordsToRelative(500, 595, 420, 140);
        galaxySizeSelector.setBounds(rect.x, rect.y, rect.width, rect.height);
        galaxySizeSelector.align(Align.top);
        stage.addActor(galaxySizeSelector);
        galaxySizeSelector.setVisible(false);

        difficultyAndNeighborTable = new Table();
        difficultyAndNeighborTable.setSkin(skin);
        rect = GameConstants.coordsToRelative(500, 405, 420, 55);
        difficultyAndNeighborTable.setBounds(rect.x, rect.y, rect.width, rect.height);
        difficultyAndNeighborTable.add(StringDB.getString("SET_DIFFICULTY") + ":", "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25));
        difficultyAndNeighborTable.add(StringDB.getString("SET_MINIMUM_NEIGHBORS") + ":", "normalFont", Color.YELLOW)
                .height(GameConstants.hToRelative(25)).spaceLeft((int) pad);
        difficultyAndNeighborTable.row();
        TextButton difficultySelectBtn = new TextButton(manager.getGamePreferences().difficulty.getName(), styleSmall);
        difficultyAndNeighborTable.add(difficultySelectBtn).height(buttonHeight).width(buttonWidth);
        difficultySelectBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                int i = manager.getGamePreferences().difficulty.ordinal();
                if (i < Difficulties.values().length - 1)
                    i++;
                else
                    i = 0;
                manager.getGamePreferences().difficulty = Difficulties.values()[i];
                TextButton btn = (TextButton) event.getListenerActor();
                btn.setText(manager.getGamePreferences().difficulty.getName());
            }
        });
        TextButton neighborCntBtn = new TextButton("" + manager.getGamePreferences().nearbySystems, styleSmall);
        difficultyAndNeighborTable.add(neighborCntBtn).height(buttonHeight).width(buttonWidth).spaceLeft((int) pad);
        neighborCntBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                int i = manager.getGamePreferences().nearbySystems;
                if (i < 8)
                    i++;
                else
                    i = 2;
                manager.getGamePreferences().nearbySystems = i;
                TextButton btn = (TextButton) event.getListenerActor();
                btn.setText("" + i);
            }
        });
        stage.addActor(difficultyAndNeighborTable);
        difficultyAndNeighborTable.setVisible(false);

        densitiesTable = new Table();
        densitiesTable.setSkin(skin);
        rect = GameConstants.coordsToRelative(960, 660, 420, 170);
        densitiesTable.setBounds(rect.x, rect.y, rect.width, rect.height);
        densitiesTable.align(Align.top);
        stage.addActor(densitiesTable);
        densitiesTable.setVisible(false);

        victoryTable = new Table();
        victoryTable.setSkin(skin);
        rect = GameConstants.coordsToRelative(420, 320, 600, 170);
        victoryTable.setBounds(rect.x, rect.y, rect.width, rect.height);
        victoryTable.align(Align.top);
        stage.addActor(victoryTable);
        victoryTable.setVisible(false);
        float textHeight = GameConstants.hToRelative(35);
        float vPad = GameConstants.hToRelative(10);
        pad = GameConstants.wToRelative(10);
        victoryTable.add(StringDB.getString("VICTORY_CONDITIONS_MENUE"), "normalFont", Color.YELLOW).height(textHeight)
                .spaceBottom((int) vPad);
        ButtonStyle bs = new ButtonStyle();
        Button b2 = new Button(bs);
        for (int i = 0; i < manager.getGamePreferences().victoryTypes.length; i++) {
            if (i % 2 == 0) {
                b2 = new Button(bs);
                victoryTable.row();
                victoryTable.add(b2).height(textHeight).spaceBottom((int) vPad);
                ;
            }
            Button button = new Button(bs);
            button.setSkin(skin);
            String text = StringDB.getString(VictoryType.values()[i].getDBName());
            button.add(text, "normalFont", Color.YELLOW).width((int) (victoryTable.getWidth() / 4 - pad));
            text = manager.getGamePreferences().victoryTypes[i] ? StringDB.getString("DISABLE", true) : StringDB
                    .getString("ENABLE", true);
            TextButton onOffButton = new TextButton(text, styleSmall);
            onOffButton.setUserObject(VictoryType.values()[i]);
            button.add(onOffButton).spaceLeft((int) pad).width((int) (victoryTable.getWidth() / 4 - pad))
                    .height(textHeight);
            onOffButton.addListener(new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    VictoryType vt = (VictoryType) event.getListenerActor().getUserObject();
                    manager.getGamePreferences().victoryTypes[vt.ordinal()] = !manager.getGamePreferences().victoryTypes[vt
                            .ordinal()];
                    TextButton btn = (TextButton) event.getListenerActor();
                    String text = manager.getGamePreferences().victoryTypes[vt.ordinal()] ? StringDB.getString(
                            "DISABLE", true) : StringDB.getString("ENABLE", true);
                    btn.setText(text);
                }
            });
            b2.add(button).spaceLeft((int) pad);
        }
    }

    public void show(boolean redrawGalaxy) {
        oldPref = new GamePreferences(manager.getGamePreferences());
        contBtn.setVisible(true);
        backBtn.setVisible(true);
        galaxyDemo.setVisible(true);
        galaxyShapeSelector.setVisible(true);
        difficultyAndNeighborTable.setVisible(true);
        drawGalaxySizeSelector();
        if (redrawGalaxy)
            drawGalaxy();
        drawDensitiesTable();
        victoryTable.setVisible(true);
    }

    public void show() {
        show(true);
    }

    public void hide() {
        contBtn.setVisible(false);
        backBtn.setVisible(false);
        galaxyDemo.setVisible(false);
        galaxyShapeSelector.setVisible(false);
        galaxySizeSelector.setVisible(false);
        difficultyAndNeighborTable.setVisible(false);
        densitiesTable.setVisible(false);
        victoryTable.setVisible(false);
    }

    private void drawDensitiesTable() {
        densitiesTable.clear();
        densitiesTable.add(
                StringDB.getString("SET_MINOR_DENSITY") + " (" + StringDB.getString("CURRENT") + ": "
                        + manager.getGamePreferences().minorDensity + ")", "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25));
        densitiesTable.row();
        float widgetHeight = GameConstants.hToRelative(25);
        float widgetPad = GameConstants.wToRelative(3);
        float widgetWidth = GameConstants.wToRelative(12);
        PercentageWidget widget = new PercentageWidget(3, skin, widgetWidth, widgetHeight, widgetPad, 20, 0, 100,
                manager.getGamePreferences().minorDensity, lineDrawable, this);
        densitiesTable.add(widget.getWidget()).height((int) (widgetHeight * 1.5f));
        densitiesTable.row();
        densitiesTable.add(
                StringDB.getString("SET_ANOMALY_DENSITY") + " (" + StringDB.getString("CURRENT") + ": "
                        + manager.getGamePreferences().anomalyDensity + ")", "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25));
        densitiesTable.row();
        widget = new PercentageWidget(4, skin, widgetWidth, widgetHeight, widgetPad, 20, 0, 100,
                manager.getGamePreferences().anomalyDensity, lineDrawable, this);
        densitiesTable.add(widget.getWidget()).height((int) (widgetHeight * 1.5f));
        densitiesTable.row();
        densitiesTable.add(
                StringDB.getString("SET_ALIENS_FREQ") + " (" + StringDB.getString("CURRENT") + ": "
                        + manager.getGamePreferences().alienFrequency + ")", "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25));
        densitiesTable.row();
        widget = new PercentageWidget(5, skin, widgetWidth, widgetHeight, widgetPad, 20, 0, 60,
                manager.getGamePreferences().alienFrequency, lineDrawable, this);
        densitiesTable.add(widget.getWidget()).height((int) (widgetHeight * 1.5f));
        densitiesTable.row();
        densitiesTable.add(StringDB.getString("ENABLE_RANDOM"), "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25)).spaceTop(GameConstants.hToRelative(5));
        densitiesTable.row();
        String text = manager.getGamePreferences().randomIsActivated ? StringDB.getString("DISABLE", true) : StringDB
                .getString("ENABLE", true);
        TextButton randomOnBtn = new TextButton(text, styleSmall);
        densitiesTable.add(randomOnBtn).height((int) GameConstants.hToRelative(35))
                .width((int) GameConstants.wToRelative(130));
        randomOnBtn.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                manager.getGamePreferences().randomIsActivated = !manager.getGamePreferences().randomIsActivated;
                TextButton btn = (TextButton) event.getListenerActor();
                String text = manager.getGamePreferences().randomIsActivated ? StringDB.getString("DISABLE", true)
                        : StringDB.getString("ENABLE", true);
                btn.setText(text);
            }
        });
        densitiesTable.row();
        densitiesTable.add(StringDB.getString("SET_MAJORS_JOINING") + ":", "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25)).spaceTop(GameConstants.hToRelative(5));
        densitiesTable.row();
        TextButton majorJoinValue = new TextButton("" + manager.getGamePreferences().majorJoinTimesShouldOccur, styleSmall);
        densitiesTable.add(majorJoinValue).height((int) GameConstants.hToRelative(35))
                .width((int) GameConstants.wToRelative(130));
        majorJoinValue.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                manager.getGamePreferences().majorJoinTimesShouldOccur++;
                if(manager.getGamePreferences().majorJoinTimesShouldOccur > 3)
                    manager.getGamePreferences().majorJoinTimesShouldOccur = 0;
                TextButton btn = (TextButton) event.getListenerActor();
                btn.setText("" + manager.getGamePreferences().majorJoinTimesShouldOccur);
            }
        });
        densitiesTable.setVisible(true);
    }

    private void drawGalaxySizeSelector() {
        galaxySizeSelector.clear();
        galaxySizeSelector.add(
                StringDB.getString("SET_GALAXY_WIDTH") + " (" + StringDB.getString("CURRENT") + ": "
                        + manager.getGridSizeX() + ")", "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25));
        galaxySizeSelector.row();
        float widgetHeight = GameConstants.hToRelative(25);
        float widgetPad = GameConstants.wToRelative(3);
        float widgetWidth = GameConstants.wToRelative(9);
        int maxSize = (Gdx.app.getType() == ApplicationType.Desktop) ? 70 : 40;
        PercentageWidget sizeWidget = new PercentageWidget(0, skin, widgetWidth, widgetHeight, widgetPad, 30, 10,
                maxSize, manager.getGamePreferences().gridSizeX, lineDrawable, this);
        galaxySizeSelector.add(sizeWidget.getWidget()).height((int) (widgetHeight * 1.5f));
        galaxySizeSelector.row();
        galaxySizeSelector.add(
                StringDB.getString("SET_GALAXY_HEIGHT") + " (" + StringDB.getString("CURRENT") + ": "
                        + manager.getGridSizeY() + ")", "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25));
        galaxySizeSelector.row();
        sizeWidget = new PercentageWidget(1, skin, widgetWidth, widgetHeight, widgetPad, 30, 10, maxSize,
                manager.getGamePreferences().gridSizeY, lineDrawable, this);
        galaxySizeSelector.add(sizeWidget.getWidget()).height((int) (widgetHeight * 1.5f));
        galaxySizeSelector.row();
        galaxySizeSelector.add(
                StringDB.getString("SET_STAR_DENSITY") + " (" + StringDB.getString("CURRENT") + ": "
                        + manager.getGamePreferences().starDensity + ")", "normalFont", Color.YELLOW).height(
                GameConstants.hToRelative(25));
        galaxySizeSelector.row();
        sizeWidget = new PercentageWidget(2, skin, widgetWidth, widgetHeight, widgetPad, 30, 10, 100,
                manager.getGamePreferences().starDensity, lineDrawable, this);
        galaxySizeSelector.add(sizeWidget.getWidget()).height((int) (widgetHeight * 1.5f));
        galaxySizeSelector.setVisible(true);
    }

    private void drawGalaxy() {
        int[][] shape = new int[manager.getGridSizeX()][manager.getGridSizeY()];
        if (!manager.getGamePreferences().generateFromShape.getImage().isEmpty()) {
            shape = ShapeReader.getShapeFromFile(
                    "data/galaxy/" + manager.getGamePreferences().generateFromShape.getImage() + ".png", manager);
        } else
            for (int j = 0; j < manager.getGridSizeY(); j++)
                for (int i = 0; i < manager.getGridSizeX(); i++)
                    shape[i][j] = 1;

        int density = manager.getGamePreferences().starDensity;
        if (!manager.getGamePreferences().generateFromShape.getImage().isEmpty())
            density = Math.min(density * 2, 100);
        int multiX = (int) (GameConstants.wToRelative(10) * 30 / manager.getGridSizeX());
        int multiY = (int) (GameConstants.hToRelative(10) * 20 / manager.getGridSizeY());
        int radius = Math.min(multiX, multiY) / 4;
        galaxyPixmap.dispose();
        DynamicTextureManager.unregister(galaxyDemo);
        galaxyPixmap = new Pixmap(manager.getGridSizeX() * multiX, manager.getGridSizeY() * multiY, Format.RGBA8888);
        Pixmap.setFilter(Filter.BiLinear);
        galaxyPixmap.setColor(new Color(0.0f, 0.0f, 0.0f, 1.0f));
        galaxyPixmap.fill();

        Color colors[] = { Color.ORANGE, Color.RED, Color.WHITE, Color.YELLOW };
        for (int y = 0; y < manager.getGridSizeY(); y++)
            for (int x = 0; x < manager.getGridSizeX(); x++)
                if ((int) (RandUtil.random() * 100) >= (100 - density) && shape[x][y] == 1) {
                    galaxyPixmap.setColor(colors[(int) (RandUtil.random() * colors.length)]);
                    galaxyPixmap.fillCircle(x * multiX + multiX / 2, y * multiY + multiY / 2, radius);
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

    @Override
    public void valueChanged(int typeID, int value) {
        switch (typeID) {
            case 0://grid size X
                if (manager.getGamePreferences().gridSizeX != value) {
                    manager.getGamePreferences().gridSizeX = value;
                    show();
                }
                break;
            case 1://grid size Y
                if (manager.getGamePreferences().gridSizeY != value) {
                    manager.getGamePreferences().gridSizeY = value;
                    show();
                }
                break;
            case 2://star density
                if (manager.getGamePreferences().starDensity != value) {
                    manager.getGamePreferences().starDensity = value;
                    show();
                }
                break;
            case 3: //minor density
                if (manager.getGamePreferences().minorDensity != value) {
                    manager.getGamePreferences().minorDensity = value;
                    show(false);
                }
                break;
            case 4: //anomaly density
                if (manager.getGamePreferences().anomalyDensity != value) {
                    manager.getGamePreferences().anomalyDensity = value;
                    show(false);
                }
                break;
            case 5: //alien frequency
                if (manager.getGamePreferences().alienFrequency != value) {
                    manager.getGamePreferences().alienFrequency = value;
                    show(false);
                }
                break;
        }
    }
}
