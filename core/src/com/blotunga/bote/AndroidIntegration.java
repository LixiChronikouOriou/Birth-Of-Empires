package com.blotunga.bote;

import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.blotunga.bote.utils.ApkExpansionSetter;

public interface AndroidIntegration {
    ApkExpansionSetter getApkExpansionSetter();
    FileHandleResolver getFileHandleResolver();
    long getAvailableMemInfo();
}
