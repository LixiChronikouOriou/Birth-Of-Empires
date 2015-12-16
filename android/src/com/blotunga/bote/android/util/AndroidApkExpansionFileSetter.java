package com.blotunga.bote.android.util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.AndroidFiles;
import com.blotunga.bote.utils.ApkExpansionSetter;

public class AndroidApkExpansionFileSetter implements ApkExpansionSetter {

    @Override
    public boolean setApkExpansionFile(int mainVersion, int patchVersion) {
        if(Gdx.files != null)
            return ((AndroidFiles) Gdx.files).setAPKExpansion(mainVersion, patchVersion);
        return false;
    }
}
