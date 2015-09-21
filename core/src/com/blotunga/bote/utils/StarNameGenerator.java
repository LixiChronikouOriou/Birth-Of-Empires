package com.blotunga.bote.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;

public class StarNameGenerator {
    private String[] starNames; // this will be kept intact to generate new names if needed
    private String[] availableNames;
    private Array<String> minorRaceNames;
    private int numAvailable;
    private int extraIndex;

    public StarNameGenerator() {
        minorRaceNames = new Array<String>();
        FileHandle handle = Gdx.files.internal("data/star/starnames.txt");
        String names = handle.readString("ISO-8859-1");
        starNames = names.split("\n");
        availableNames = starNames.clone();
        numAvailable = availableNames.length;
        extraIndex = 1;
    }

    public void InitMinorRacesNames(Array<String> names) {
        minorRaceNames.addAll(names);
    }

    public Pair<String, Boolean> getNextRandomSectorName(IntPoint coord, boolean isMinor) {
        String name;
        Pair<String, Boolean> p = new Pair<String, Boolean>("", isMinor);
        if (isMinor && minorRaceNames.size != 0) {
            int random = (int) (RandUtil.random() * minorRaceNames.size);
            name = minorRaceNames.get(random);
            minorRaceNames.removeIndex(random);
            p.setFirst(name);
            return p;
        }
        p.setSecond(false);
        name = getNewName();
        p.setFirst(name);
        return p;
    }

    private String getNewName() {
        String name = "";
        if (numAvailable == 0) {
            extraIndex++;
            for (int i = 0; i < starNames.length; i++) {
                availableNames[i] = starNames[i] + " " + extraIndex;
            }
            numAvailable = availableNames.length;
        }

        int r = (int) (RandUtil.random() * numAvailable);
        name = availableNames[r];
        availableNames[r] = availableNames[numAvailable - 1];
        numAvailable--;
        return name.trim();
    }
}
