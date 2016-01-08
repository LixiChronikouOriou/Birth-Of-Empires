package com.blotunga.bote.utils;

import java.util.Iterator;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ObjectMap;

public class DynamicTextureManager {
    private ObjectMap<TextureRegion, Pixmap> theTextureMap;

    public DynamicTextureManager() {
        theTextureMap = new ObjectMap<TextureRegion, Pixmap>();
    }

    public void register(TextureRegion t, Pixmap p) {
        theTextureMap.put(t, p);
    }

    public void unregisterAndDispose(TextureRegion t) {
        theTextureMap.get(t).dispose();
        t.getTexture().dispose();
        theTextureMap.remove(t);
    }

    private void disposeAll() {
        for (Iterator<ObjectMap.Entry<TextureRegion, Pixmap>> iter = theTextureMap.entries().iterator(); iter.hasNext(); ) {
            ObjectMap.Entry<TextureRegion, Pixmap> e = iter.next();
            e.key.getTexture().dispose();
            e.value.dispose();
        }
    }

    public Pixmap getPixmap(TextureRegion t) {
        return theTextureMap.get(t);
    }

    public void clear() {
        disposeAll();
        theTextureMap.clear();
    }
}