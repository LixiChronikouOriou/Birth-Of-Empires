package com.blotunga.bote.android;

import java.io.IOException;

import android.os.Bundle;
import android.view.WindowManager;

import com.android.vending.expansion.zipfile.APKExpansionSupport;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.LifecycleListener;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.badlogic.gdx.backends.android.CustomAndroidAudio;
import com.blotunga.bote.BotE;
import com.blotunga.bote.android.util.AndroidInfo;
import com.blotunga.bote.android.util.ZipFileHandleResolver;
import com.blotunga.bote.constants.GameConstants;

public class AndroidLauncher extends AndroidApplication {
    private CustomAndroidAudio internalAudio;
    private int wasFocusChanged = -1;
    private boolean isWaitingForAudio = false;
    private AndroidApplicationConfiguration config;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        config = new AndroidApplicationConfiguration();
        config.useImmersiveMode = true;
        config.numSamples = 2;
        FileHandleResolver resolver = null;
        if (GameConstants.RunFromGooglePlay) {
            try {
                AndroidInfo.expansionFile = APKExpansionSupport.getAPKExpansionZipFile(getBaseContext(),
                        GameConstants.apkExpansionFileVersion, 0);
                if (AndroidInfo.expansionFile != null) {
                    resolver = new ZipFileHandleResolver();
                }
            } catch (IOException e) {
            }
        }
        initialize(new BotE(resolver), config);
        if (GameConstants.RunFromGooglePlay) {
            internalAudio = new CustomAndroidAudio(getContext(), config);
            Gdx.audio = internalAudio;
            // Add a specialized audio lifecycle listener
            addLifecycleListener(new LifecycleListener() {

                @Override
                public void resume() {
                    internalAudio.resume();
                }

                @Override
                public void pause() {
                    internalAudio.pause();
                }

                @Override
                public void dispose() {
                    internalAudio.dispose();
                }
            });
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (GameConstants.RunFromGooglePlay) {
            if (internalAudio == null) { // something was fucked up, recreate
                internalAudio = new CustomAndroidAudio(getContext(), config);
            }
            Gdx.audio = internalAudio;
            if (this.wasFocusChanged == 1 || this.wasFocusChanged == -1) {
                this.isWaitingForAudio = false;
            }
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (GameConstants.RunFromGooglePlay) {
            if (hasFocus) {
                this.wasFocusChanged = 1;
                if (this.isWaitingForAudio) {
                    this.internalAudio.resume();
                    this.isWaitingForAudio = false;
                }
            } else {
                this.wasFocusChanged = 0;
            }
        }
    }

    @Override
    public void onRestart() {
        super.onRestart();
        if (markerExists())
            GameConstants.RunFromGooglePlay = true;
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
