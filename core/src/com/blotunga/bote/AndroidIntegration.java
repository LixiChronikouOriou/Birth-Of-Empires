package com.blotunga.bote;

import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.blotunga.bote.utils.ApkExpansionSetter;

public interface AndroidIntegration {
    public ApkExpansionSetter getApkExpansionSetter();
    public FileHandleResolver getFileHandleResolver();
    public long getAvailableMemInfo();
}
