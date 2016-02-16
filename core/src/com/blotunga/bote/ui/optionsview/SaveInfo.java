package com.blotunga.bote.ui.optionsview;

import java.util.Date;

import com.blotunga.bote.constants.Difficulties;

public class SaveInfo implements Comparable<SaveInfo> {
    static public boolean sortByName;
    public String fileName;
    public String majorID;
    public int width;
    public int height;
    public Date date;
    public String shape;
    public int currentTurn;
    public Difficulties difficulty;

    public SaveInfo() {
        sortByName = true;
    }

    @Override
    public int compareTo(SaveInfo o) {
        if (sortByName)
            return fileName.compareTo(o.fileName);
        else
            return date.compareTo(o.date);
    }
}
