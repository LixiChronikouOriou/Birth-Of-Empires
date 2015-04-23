package com.blotunga.bote.android;

import java.io.IOException;

import android.os.Bundle;
import android.view.WindowManager;

import com.android.vending.expansion.zipfile.APKExpansionSupport;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.badlogic.gdx.backends.android.CustomAndroidAudio;
import com.blotunga.bote.BotE;
import com.blotunga.bote.android.util.AndroidInfo;
import com.blotunga.bote.android.util.ZipFileHandleResolver;
import com.blotunga.bote.constants.GameConstants;

public class AndroidLauncher extends AndroidApplication {
	private Audio internalAudio;
	@Override
	protected void onCreate (Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		if(Gdx.files.internal("data/marker").exists())
			GameConstants.RunFromGooglePlay = true;
		AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
		config.useImmersiveMode = true;
		config.numSamples = 2;
		FileHandleResolver resolver = null;
		if(GameConstants.RunFromGooglePlay) {
		    try {
		        AndroidInfo.expansionFile = APKExpansionSupport.getAPKExpansionZipFile(getBaseContext(),1,0);
		        if(AndroidInfo.expansionFile != null) {
		        	resolver = new ZipFileHandleResolver();	        	
		        }
		    } catch (IOException e) {
		    }
		}
		initialize(new BotE(resolver), config);
		if(GameConstants.RunFromGooglePlay) {
			internalAudio = new CustomAndroidAudio(getContext(), config);
			Gdx.audio = internalAudio;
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
		if(GameConstants.RunFromGooglePlay) {
			Gdx.audio = internalAudio;
		}
	}
}
