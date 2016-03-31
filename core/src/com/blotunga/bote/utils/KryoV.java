package com.blotunga.bote.utils;

import com.esotericsoftware.kryo.Kryo;

public class KryoV extends Kryo {
    int saveVersion = 0;

    public KryoV() {
        super();
        saveVersion = 0;
    }

    public void setSaveVersion(int saveVersion) {
        this.saveVersion = saveVersion;
    }

    public int getSaveVersion() {
        return saveVersion;
    }
}
