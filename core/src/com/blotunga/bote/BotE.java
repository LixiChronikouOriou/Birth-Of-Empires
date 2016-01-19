package com.blotunga.bote;

import java.nio.IntBuffer;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.BufferUtils;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;

public class BotE extends ScreenManager {
    public BotE() {
        this((AndroidIntegration) null);
    }

    public BotE(AndroidIntegration integrator) {
        super(integrator);
    }

    public BotE(String[] arg) {
        super(arg);
    }

    @Override
    public void create() {
        Gdx.app.setLogLevel(Application.LOG_INFO);
        Gdx.graphics.setContinuousRendering(false);
        super.create();
        //initialize preferences
        switch (Gdx.app.getType()) {
            case Android:
                Gdx.input.setCatchBackKey(true);
                break;
            default:
                break;
        }
        IntBuffer buf = BufferUtils.newIntBuffer(16);
        Gdx.gl.glGetIntegerv(GL20.GL_MAX_TEXTURE_SIZE, buf);
        final int maxSize = buf.get(0);
        Thread th = new Thread(new Runnable() {
            @Override
            public void run() {
                StringDB.Init();
                Init(maxSize); // initializes the ResourceManager
            }
        });
        th.run();
        setView(ViewTypes.MAIN_MENU, true);
    }

    @Override
    public void dispose() {
        saveGameSettings();
        super.dispose();
    }
}