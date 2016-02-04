package com.blotunga.bote.constants;

import com.badlogic.gdx.graphics.Color;

/**
 * @author dragon
 * The number represents the upper limit for the range so for example 0-24 we have WEAK
 */
public enum ScanPower {
    NONE(0),
    WEAK(25),
    MEDIUM(50),
    STRONG(75),
    VERY_STRING(Integer.MAX_VALUE);

    private int limit;
    ScanPower(int limit) {
        this.limit = limit;
    }

    public int getLimit() {
        return limit;
    }

    public static Color getColor(int power, float alpha) {
        Color color = new Color(245 / 255.0f, 0, 0, alpha);
        if (power >= STRONG.limit)
            color = new Color(0, 245 / 255.0f, 0, alpha);
        else if (power >= MEDIUM.limit)
            color = new Color(50 / 255.0f, 180 / 255.0f, 50 / 255.0f, alpha);
        else if (power >= WEAK.limit)
            color = new Color(230 / 255.0f, 230 / 255.0f, 20 / 255.0f, alpha);
        else if (power > NONE.limit)
            color = new Color(230 / 255.0f, 100 / 255.0f, 0, alpha);
        return color;
    }

    public static String getName(int power) {
        String name = "SCAN_NONE";
        if (power >= STRONG.limit)
            name = "SCAN_VERY_STRONG";
        else if (power >= MEDIUM.limit)
            name = "SCAN_STRONG";
        else if (power >= WEAK.limit)
            name = "SCAN_MEDIUM";
        else if (power > NONE.limit)
            name = "SCAN_ WEAK";
        return name;
    }
}
