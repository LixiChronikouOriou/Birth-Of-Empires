package com.blotunga.bote;

import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.ui.optionsview.SaveInfo;

public interface DriveIntegration {
    public void writeSavesToDrive(Array<SaveInfo> saveInfos);
    public void readSavesFromDrive();
}
