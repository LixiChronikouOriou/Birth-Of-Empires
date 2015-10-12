package com.blotunga.bote.android;

import android.os.Bundle;
import android.view.WindowManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.badlogic.gdx.backends.android.AndroidFiles;
import com.blotunga.bote.BotE;
import com.blotunga.bote.android.util.ZipFileHandleResolver;
import com.blotunga.bote.constants.GameConstants;

public class AndroidLauncher extends AndroidApplication {
    private AndroidApplicationConfiguration config;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        config = new AndroidApplicationConfiguration();
        config.useImmersiveMode = true;
        config.numSamples = 2;
        FileHandleResolver resolver = null;
        if(markerExists())
            resolver = new ZipFileHandleResolver();
        initialize(new BotE(resolver), config);
        if(resolver != null)
            ((AndroidFiles) Gdx.files).setAPKExpansion(GameConstants.apkExpansionFileVersion, 0);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private boolean markerExists() {
        String fileName = "data/marker";
        try {
            this.getAssets().open(fileName).close(); // Check if file exists.
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
