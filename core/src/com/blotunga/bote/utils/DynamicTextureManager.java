package com.blotunga.bote.utils;

import java.util.Iterator;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entries;

public class DynamicTextureManager {
    private final class MapData {
        Pixmap pixmap;
        int width;
        int height;
    }

    private ObjectMap<TextureRegion, MapData> theTextureMap;

    public DynamicTextureManager() {
        theTextureMap = new ObjectMap<TextureRegion, DynamicTextureManager.MapData>();
    }

    public void reload() {
        for (Iterator<ObjectMap.Entry<TextureRegion, MapData>> iter = theTextureMap.entries().iterator(); iter.hasNext(); ) {
            ObjectMap.Entry<TextureRegion, MapData> e = iter.next();
            TextureRegion t = e.key;
            MapData d = e.value;

            Texture tex = new Texture(d.pixmap);
            TextureRegion tr;
            if (d.width == -1 || d.height == -1) {
                tr = new TextureRegion(tex);
            } else {
                tr = new TextureRegion(tex, d.width, d.height);
            }
            t.setRegion(tr);
        }
    }

    public void register(TextureRegion t, Pixmap p) {
        register(t, p, -1, -1);
    }

    public void register(TextureRegion t, Pixmap p, int width, int height) {
        MapData d = new MapData();
        d.pixmap = p;
        d.width = width;
        d.height = height;
        theTextureMap.put(t, d);
    }

    public void unregisterAndDispose(TextureRegion t) {
        theTextureMap.get(t).pixmap.dispose();
        t.getTexture().dispose();
        theTextureMap.remove(t);
    }

    private void disposeAll() {
        for (Iterator<ObjectMap.Entry<TextureRegion, MapData>> iter = theTextureMap.entries().iterator(); iter.hasNext(); ) {
            ObjectMap.Entry<TextureRegion, MapData> e = iter.next();
            e.key.getTexture().dispose();
            e.value.pixmap.dispose();
        }
    }

    public Pixmap getPixmap(TextureRegion t) {
        return theTextureMap.get(t).pixmap;
    }

    public void clear() {
        disposeAll();
        theTextureMap.clear();
    }
}