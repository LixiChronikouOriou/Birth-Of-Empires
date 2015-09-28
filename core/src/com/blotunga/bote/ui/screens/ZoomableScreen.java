package com.blotunga.bote.ui.screens;

import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.tests.utils.OrthoCamController;
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.GamePreferences;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ui.LeftSideBar;
import com.blotunga.bote.utils.GestureCameraController;
import com.blotunga.bote.utils.IntPoint;
import com.blotunga.bote.utils.SimpleDirectionGestureDetector;

public abstract class ZoomableScreen extends DefaultScreen {
    private final OrthographicCamera camera;
    private GestureCameraController cameraControllerGesture;
    private OrthoCamController cameraControllerOrtho;
    private GestureDetector cameraGestureDetector;
    private Image background;
    protected Image backgroundBottom;
    private String menuPath;
    protected Skin skin;
    protected final InputMultiplexer inputs;
    protected Stage mainStage;
    protected final LeftSideBar sidebarLeft;
    private String bgFile = "";
    private String bgBottomFile = "";
    private float initialZoom;
    private boolean zoomable; 
    private Texture lockTexture;

    public ZoomableScreen(final ScreenManager screenManager, String backgroundFile, String backgroundBottomFile) {
        super(screenManager);
        bgFile = backgroundFile;
        bgBottomFile = backgroundBottomFile;
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        zoomable = false;

        sidebarLeft = screenManager.getSidebarLeft();

        camera = new OrthographicCamera(w, h);
        camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
        camera.update();

        cameraControllerGesture = new GestureCameraController(camera, 0.4f, 1.0f);
        cameraGestureDetector = new GestureDetector(cameraControllerGesture);
        cameraControllerOrtho = new OrthoCamController(camera, 0.4f, 0.8f);

        mainStage = new Stage();
        mainStage.getViewport().setCamera(camera);

        inputs = new InputMultiplexer();
        inputs.addProcessor(cameraGestureDetector);
        inputs.addProcessor(cameraControllerOrtho);
        inputs.addProcessor(mainStage);
        inputs.addProcessor(sidebarLeft.getStage());

        final Major playerRace = screenManager.getRaceController().getPlayerRace();
        inputs.addProcessor(new SimpleDirectionGestureDetector(new SimpleDirectionGestureDetector.DirectionListener() {
            Array<IntPoint> systemList = playerRace.getEmpire().getSystemList();
            int currentIndex = systemList.indexOf(sidebarLeft.getStarSystemCoord(), false);

            public void applyNewIndex() {                
                screenManager.getUniverseMap().setSelectedCoordValue(systemList.get(currentIndex));
                show();
            }

            @Override
            public void onUp() {
                onLeft();
            }

            @Override
            public void onRight() {
                if(!zoomable) {
                    if (currentIndex < systemList.size - 1)
                        currentIndex++;
                    else
                        currentIndex = 0;
                    applyNewIndex();
                }
            }

            @Override
            public void onLeft() {
                if(!zoomable) {                    
                    if (currentIndex > 0)
                        currentIndex--;
                    else
                        currentIndex = systemList.size - 1;
                    applyNewIndex();
                }
            }

            @Override
            public void onDown() {
                onRight();
            }
        }));
        setInputProcessor(inputs);

        menuPath = "graphics/backgrounds/" + getResourceManager().getRaceController().getPlayerRace().getPrefix();
        int offset = 0;
        if (!backgroundBottomFile.isEmpty()) {
            float bottomWidth = GameConstants.hToRelative(190);
            offset = (int) bottomWidth;
            TextureRegion bgTexture = new TextureRegion(screenManager.loadTextureImmediate(menuPath
                    + backgroundBottomFile + ".jpg"));
            backgroundBottom = new Image(bgTexture);
            backgroundBottom.setBounds(sidebarLeft.getPosition().getWidth(), 0, Gdx.graphics.getWidth()
                    - sidebarLeft.getPosition().getWidth(), bottomWidth);
            backgroundBottom.addListener(new InputListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    System.out.println("x = " + x + " y = " + y);
                    return false;
                }
            });

            mainStage.addActor(backgroundBottom);
        }
        if (!backgroundFile.isEmpty()) {
            TextureRegion bgTexture = new TextureRegion(screenManager.loadTextureImmediate(menuPath + backgroundFile
                    + ".jpg"));
            background = new Image(bgTexture);
            background.setBounds(sidebarLeft.getPosition().getWidth(), offset, Gdx.graphics.getWidth()
                    - sidebarLeft.getPosition().getWidth(), Gdx.graphics.getHeight() - offset);
            background.addListener(new InputListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    System.out.println("x = " + x + " y = " + y);
                    return false;
                }

                @Override
                public boolean keyDown(InputEvent event, int keycode) {
                    Array<IntPoint> systemList = playerRace.getEmpire().getSystemList();
                    int currentIndex = systemList.indexOf(sidebarLeft.getStarSystemCoord(), false);
                    if (keycode == Keys.LEFT) {
                        if (currentIndex > 0)
                            currentIndex--;
                        else
                            currentIndex = systemList.size - 1;
                        screenManager.getUniverseMap().setSelectedCoordValue(systemList.get(currentIndex));
                        show();
                    } else if (keycode == Keys.RIGHT) {
                        if (currentIndex < systemList.size - 1)
                            currentIndex++;
                        else
                            currentIndex = 0;
                        screenManager.getUniverseMap().setSelectedCoordValue(systemList.get(currentIndex));
                        show();
                    }
                    return false;
                }
            });
            mainStage.addActor(background);
        }
        mainStage.setKeyboardFocus(background);

        skin = sidebarLeft.getSkin();
        initialZoom = camera.zoom;
        cameraControllerOrtho.setEnabled(zoomable);
        cameraControllerGesture.setEnabled(zoomable);

        //FIXME: after libgdx gets the patch
        lockTexture = new Texture(Gdx.files.internal("ui/lock_closed.png"), true);
        lockTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        Sprite sp = new Sprite(lockTexture);
        sp.setColor(Color.RED);
        SpriteDrawable drawable = new SpriteDrawable(sp);
        final Image lockImage = new Image(drawable);
        if(Gdx.app.getType() != ApplicationType.Desktop)
            lockImage.setVisible(true);
        else
            lockImage.setVisible(false);
        Rectangle rect = GameConstants.coordsToRelative(1150, 810, 50, 50);
        lockImage.setBounds(sidebarLeft.getPosition().width + rect.x, rect.y, rect.width, rect.height);
        mainStage.addActor(lockImage);
        lockImage.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                zoomable = !zoomable;
                cameraControllerOrtho.setEnabled(zoomable);
                cameraControllerGesture.setEnabled(zoomable);
                String path = "ui/lock_closed.png";
                Color color = Color.RED;
                if(zoomable){
                    path = "ui/lock_open.png";
                    color = Color.GREEN;                    
                } else{
                    resetPositionAndZoom();
                }
                lockTexture.dispose();
                lockTexture = new Texture(Gdx.files.internal(path), true);
                lockTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
                Sprite sp = new Sprite(lockTexture);
                sp.setColor(color);
                SpriteDrawable drawable = new SpriteDrawable(sp);
                lockImage.setDrawable(drawable);
                return false;
            }
        });
    }

    public void setBackground(String backgroundFile) {
        background.setDrawable(new TextureRegionDrawable(new TextureRegion(game.loadTextureImmediate(menuPath
                + backgroundFile + ".jpg"))));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        sidebarLeft.getStage().act(1 / 30.0f);
        sidebarLeft.getStage().draw();

        mainStage.act(1 / 30.0f);
        mainStage.draw();
    }

    @Override
    public void resize(int width, int height) {
        sidebarLeft.getStage().getViewport().update(width, height, true);
        mainStage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        lockTexture.dispose();
    }

    @Override
    public void show() {
        if (game.getGameSettings().isLowMemProfile()) {
            if (!bgFile.isEmpty()) {
                TextureRegion bgTexture = new TextureRegion(game.loadTextureImmediate(menuPath + bgFile + ".jpg"));
                background.setDrawable(new TextureRegionDrawable(bgTexture));
            }
            if (!bgBottomFile.isEmpty()) {
                TextureRegion bgTexture = new TextureRegion(game.loadTextureImmediate(menuPath + bgBottomFile + ".jpg"));
                backgroundBottom.setDrawable(new TextureRegionDrawable(bgTexture));
            }
        }
        setInputProcessor(inputs);
        sidebarLeft.showInfo();
    }

    @Override
    public void hide() {
        resetPositionAndZoom();
        if (game.getGameSettings().isLowMemProfile()) {
            if (!bgFile.isEmpty()) {
                String path = menuPath + bgFile + ".jpg";
                if (game.getAssetManager().isLoaded(path))
                    game.getAssetManager().unload(path);
            }
            if (!bgBottomFile.isEmpty()) {
                String path = menuPath + bgBottomFile + ".jpg";
                if (game.getAssetManager().isLoaded(path))
                    game.getAssetManager().unload(path);
            }
        }
    }

    public LeftSideBar getLeftSideBar() {
        return sidebarLeft;
    }

    public void setBackgroundSize(int width, int height) {
        background.setSize(width, height);
    }

    public void resetPositionAndZoom() {
        camera.zoom = initialZoom;
        camera.update();
        mainStage.getViewport().update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }
}
