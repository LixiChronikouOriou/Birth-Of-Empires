package com.blotunga.bote;

import java.nio.IntBuffer;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.BufferUtils;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.utils.ApkExpansionSetter;

public class BotE extends ScreenManager {
    private ApkExpansionSetter apkExpansionSetter;

    public BotE() {
        this((FileHandleResolver) null, (ApkExpansionSetter) null);
    }

    public BotE(FileHandleResolver resolver, ApkExpansionSetter apkExpansionSetter) {
        super(resolver);
        this.apkExpansionSetter = apkExpansionSetter;
    }

    public BotE(String[] arg) {
        super(arg);
    }

    @Override
    public void create() {
        Gdx.app.setLogLevel(Application.LOG_INFO);
        Gdx.graphics.setContinuousRendering(false);
        if(getResolver() != null && apkExpansionSetter != null)
            apkExpansionSetter.setApkExpansionFile(GameConstants.apkExpansionFileVersion, 0);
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