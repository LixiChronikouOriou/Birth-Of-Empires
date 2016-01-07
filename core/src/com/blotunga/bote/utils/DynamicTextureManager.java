package com.blotunga.bote.utils;

import java.util.Map.Entry;
import java.util.Set;
import java.util.WeakHashMap;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

public class DynamicTextureManager {
    private static final class MapData {
        Pixmap pixmap;
        int width;
        int height;
    }

    private static WeakHashMap<TextureRegion, MapData> theTextureMap = new WeakHashMap<TextureRegion, MapData>();
    private static WeakHashMap<Image, MapData> theImageMap = new WeakHashMap<Image, MapData>();

    public static void reload() {
        Set<Entry<TextureRegion, MapData>> es = theTextureMap.entrySet();
        for (Entry<TextureRegion, MapData> e : es) {
            TextureRegion i = e.getKey();
            MapData d = e.getValue();

            Texture t = new Texture(d.pixmap);
            TextureRegion tr;
            if (d.width == -1 || d.height == -1) {
                tr = new TextureRegion(t);
            } else {
                tr = new TextureRegion(t, d.width, d.height);
            }
            i.setRegion(tr);
        }

        Set<Entry<Image, MapData>> esi = theImageMap.entrySet();
        for (Entry<Image, MapData> e : esi) {
            Image i = e.getKey();
            MapData d = e.getValue();

            Texture t = new Texture(d.pixmap);
            TextureRegion tr;
            if (d.width == -1 || d.height == -1) {
                tr = new TextureRegion(t);
            } else {
                tr = new TextureRegion(t, d.width, d.height);
            }
            i.setDrawable(new TextureRegionDrawable(tr));
        }
    }

    public static void register(TextureRegion i, Pixmap p) {
        register(i, p, -1, -1);
    }

    public static void register(TextureRegion i, Pixmap p, int width, int height) {
        MapData d = new MapData();
        d.pixmap = p;
        d.width = width;
        d.height = height;
        theTextureMap.put(i, d);
    }

    public static void unregisterAndDispose(TextureRegion i) {
        theTextureMap.remove(i);
    }

    public static void register(Image i, Pixmap p) {
        register(i, p, -1, -1);
    }

    public static Pixmap getPixmap(TextureRegion i) {
        return theTextureMap.get(i).pixmap;
    }

    public static Pixmap getPixmap(Image i) {
        return theImageMap.get(i).pixmap;
    }

    public static void register(Image i, Pixmap p, int width, int height) {
        MapData d = new MapData();
        d.pixmap = p;
        d.width = width;
        d.height = height;
        theImageMap.put(i, d);
    }

    public static void unregister(Image i) {
        theImageMap.remove(i);
    }

    public static void clear() {
        theTextureMap.clear();
        theImageMap.clear();
    }
}