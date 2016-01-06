package com.blotunga.bote.utils.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;

public class VerticalScroller extends ScrollPane {

    private ScrollEvent event;

    public VerticalScroller(Actor widget) {
        super(widget);
    }

    public void setEventHandler(ScrollEvent event) {
        this.event = event;
    }

    @Override
    protected void visualScrollY(float pixelsY) {
        super.visualScrollY(pixelsY);
        if (event != null)
            event.scrollEventY(pixelsY);
    }
}
