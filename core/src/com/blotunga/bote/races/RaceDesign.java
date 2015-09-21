package com.blotunga.bote.races;

import com.badlogic.gdx.graphics.Color;

public class RaceDesign {
    public Color clrSector;					///<!!! Sector color
    public Color clrSmallBtn;
    public Color clrLargeBtn;
    public Color clrSmallText;
    public Color clrNormalText;
    public Color clrSecondText;
    public Color clrGalaxySectorText;
    public Color clrListMarkTextColor;		///<!!! color for a text if selected
    public Color clrListMarkPenColor;		///<!!! color of margin of an element in a list
    public Color clrRouteColor;				///<!!! trade or resource route color
    public String fontName;

    public RaceDesign() {
        reset();
    }

    public void reset() {
        clrSector = Color.valueOf("C8C8C8FF");
        clrSmallBtn = Color.BLACK;
        clrLargeBtn = Color.BLACK;
        clrSmallText = Color.BLACK;
        clrNormalText = Color.BLACK;
        clrSecondText = Color.BLACK;
        clrGalaxySectorText = Color.WHITE;
        clrListMarkTextColor = Color.valueOf("DCDCDCFF");
        clrListMarkPenColor = Color.valueOf("8CC4CBFF");
        clrRouteColor = Color.WHITE;
        fontName = "YoungSerif-Regular";
    }

    public static Color stringToColor(String RGB) {
        String[] strings = RGB.split(",");
        int[] values = new int[3];
        for (int i = 0; i < strings.length; i++)
            values[i] = Integer.parseInt(strings[i]);
        return new Color(values[0] / 255f, values[1] / 255f, values[2] / 255f, 1.0f);
    }
}
