package com.blotunga.bote.events;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.races.Race;

public class EventAlienEntity extends EventScreen {
    private String path;

    public EventAlienEntity(ResourceManager game, String alienEntityId, String headLine, String text) {
        super(game, "AlienEntity", headLine, text);
        Race alien = game.getRaceController().getRace(alienEntityId);
        path = "graphics/races/" + alien.getGraphicFileName() + ".png";
        type = EventScreenType.EVENT_SCREEN_TYPE_ALIEN_ENTITY;
        game.getAssetManager().load(path, Texture.class, textureParam);
    }

    @Override
    public void show() {
        super.show();
        Rectangle rect = GameConstants.coordsToRelative(0, 810, 1440, 70);
        headLineTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        headLineTable.clear();
        headLineTable.add(headLine, "hugeFont", normalColor);

        rect = GameConstants.coordsToRelative(35, 490, 233, 233);
        Image image = new Image(game.getAssetManager().get(path, Texture.class));
        image.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(image);

        rect = GameConstants.coordsToRelative(300, 495, 840, 240);
        Label desc = new Label(text, skin, "largeFont", normalColor);
        desc.setWrap(true);
        desc.setAlignment(com.badlogic.gdx.utils.Align.center);
        desc.setTouchable(Touchable.disabled);
        desc.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(desc);
    }

    @Override
    public void dispose() {
        if (game.getAssetManager().isLoaded(path))
            game.getAssetManager().unload(path);
        super.dispose();
    }
}
