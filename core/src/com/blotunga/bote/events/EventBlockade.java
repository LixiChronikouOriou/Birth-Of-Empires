package com.blotunga.bote.events;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.constants.GameConstants;

public class EventBlockade extends EventScreen {
    public EventBlockade(ResourceManager game, String headline, String text) {
        super(game, "Blockade", headline, text);
        type = EventScreenType.EVENT_SCREEN_TYPE_BLOCKADE;
    }

    @Override
    public void show() {
        super.show();
        Rectangle rect = GameConstants.coordsToRelative(0, 810, 1440, 70);
        headLineTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        headLineTable.clear();
        headLineTable.add(headLine, "hugeFont", normalColor);

        rect = GameConstants.coordsToRelative(10, 445, 1420, 80);
        Label desc = new Label(text, skin, "largeFont", normalColor);
        desc.setWrap(true);
        desc.setAlignment(com.badlogic.gdx.utils.Align.center);
        desc.setTouchable(Touchable.disabled);
        desc.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(desc);
    }
}
