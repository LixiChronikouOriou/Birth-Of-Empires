package com.blotunga.bote.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScalingViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class ScalingTest extends ApplicationAdapter {

    int worldWidth = 1280;
    int worldHeight = 720;

    SpriteBatch batch;
    OrthographicCamera camera;
    Stage stage;

    @Override
    public void create () {
        Gdx.graphics.setContinuousRendering(false);
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        Viewport viewport = new ScalingViewport(Scaling.fit, worldWidth, worldHeight);
        viewport.setCamera(camera);
        stage = new Stage(viewport);
        Image image = new Image(new Texture(Gdx.files.internal("graphics/events/Startmenu.jpg")));
        image.setFillParent(true);
        stage.addActor(image);
//        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }
    
    @Override
    public void resize (int width, int height) {
        System.err.println(width + " " + height);
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void render () {
        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    public static void main (String[] args) {
        new LwjglApplication(new ScalingTest(), "", 800, 600);
    }
}