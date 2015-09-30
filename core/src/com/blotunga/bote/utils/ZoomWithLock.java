package com.blotunga.bote.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.tests.utils.OrthoCamController;
import com.badlogic.gdx.utils.Disposable;

public class ZoomWithLock extends InputMultiplexer implements Disposable {
    private GestureCameraController cameraControllerGesture;
    public OrthoCamController cameraControllerOrtho;
    private GestureDetector cameraGestureDetector;
    private float initialZoom;
    private boolean zoomable;
    private Texture lockTexture;
    private Stage stage;
    private OrthographicCamera camera;
    private Image lockImage;

    public ZoomWithLock(OrthographicCamera camera, Stage stage, Rectangle lockBounds) {
        this.camera = camera;
        this.stage = stage;
        cameraControllerGesture = new GestureCameraController(camera, 0.4f, 1.0f);
        cameraGestureDetector = new GestureDetector(cameraControllerGesture);
        cameraControllerOrtho = new OrthoCamController(camera, 0.4f, 0.8f);
        this.addProcessor(cameraGestureDetector);
        this.addProcessor(cameraControllerOrtho);
        this.addProcessor(stage);

        initialZoom = camera.zoom;
        zoomable = false;
        cameraControllerOrtho.setEnabled(zoomable);
        cameraControllerGesture.setEnabled(zoomable);

        //FIXME: after libgdx gets the patch
        lockTexture = new Texture(Gdx.files.internal("ui/lock_closed.png"), true);
        lockTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        Sprite sp = new Sprite(lockTexture);
        sp.setColor(Color.RED);
        SpriteDrawable drawable = new SpriteDrawable(sp);
        lockImage = new Image(drawable);
        if(Gdx.app.getType() != ApplicationType.Desktop)
            lockImage.setVisible(true);
        else
            lockImage.setVisible(false);
        lockImage.setBounds(lockBounds.x, lockBounds.y, lockBounds.width, lockBounds.height);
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

    public void resetPositionAndZoom() {
        camera.zoom = initialZoom;
        camera.update();
        stage.getViewport().update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    public Image getImage() {
        return lockImage;
    }

    public boolean isZoomable() {
        return zoomable;
    }

    @Override
    public void dispose() {
        lockTexture.dispose();
    }
}
