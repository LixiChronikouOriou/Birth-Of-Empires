package com.blotunga.bote.utils.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.utils.Array;

public class CompositeImage extends Image {
    private Array<Image> componentImages;

    public CompositeImage() {
        componentImages = new Array<Image>();
    }

    public void clear() {
        componentImages.clear();
    }

    public void add(Image img) {
        componentImages.add(img);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        for (Image i : componentImages)
            i.draw(batch, parentAlpha);
    }
}
