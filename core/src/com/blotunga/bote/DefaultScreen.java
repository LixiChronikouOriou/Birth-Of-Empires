/*
 * Copyright (C) 2014-2016 Blotunga
 *
 * This file is part of the Birth of the Empires project.
 *
 * Licensed under Mozilla Public License, v. 2.0. (the "License").
 * You may not use this file except in compliance with
 * the License. You may obtain a copy of the License at:
 *
 * http://mozilla.org/MPL/2.0/
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.blotunga.bote;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.utils.IntPoint;
import com.blotunga.bote.utils.ui.CompositeImage;

public abstract class DefaultScreen implements Screen {
    protected ResourceManager game;
    int subMenu;

    public DefaultScreen(ResourceManager game) {
        this.game = game;
    }

    public void setInputProcessor(InputProcessor inputProcessor) {
        Gdx.input.setInputProcessor(inputProcessor);
    }

    public ResourceManager getResourceManager() {
        return game;
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
    }

    public Image drawLine(float x1, float x2, float y1, float y2, float lineWidth, Color color) {
        Texture lineTexture = game.getAssetManager().get(GameConstants.UI_BG_SIMPLE, Texture.class);
        Image rangeImage = new Image();
        rangeImage.setTouchable(Touchable.disabled);
        Sprite sp = new Sprite(lineTexture);
        sp.setColor(color);
        rangeImage.setOrigin(rangeImage.getImageWidth() / 2, rangeImage.getImageHeight());
        rangeImage.setDrawable(new SpriteDrawable(sp));

        float dist = GameConstants.distBetween(x1, x2, y1, y2);
        rangeImage.setBounds(x1, y1 - lineWidth / 2, lineWidth, dist);
        float angle = GameConstants.angleBetween(x1, x2, y1, y2);
        rangeImage.rotateBy((-1) * angle);
        return rangeImage;
    }

    public Image drawLine(IntPoint begin, IntPoint end, float lineWidth, Color color) {
        float x1 = begin.x * GamePreferences.spriteSize;
        float x2 = end.x * GamePreferences.spriteSize;
        float y1 = begin.y * GamePreferences.spriteSize;
        float y2 = end.y * GamePreferences.spriteSize;

        x1 += GamePreferences.spriteSize / 2;
        x2 += GamePreferences.spriteSize / 2;
        y1 += GamePreferences.spriteSize / 2;
        y2 += GamePreferences.spriteSize / 2;

        return drawLine(x1, x2, y1, y2, lineWidth, color);
    }

    public CompositeImage drawDashedLine(float x1, float x2, float y1, float y2, float lineWidth, Color color,
            float dashLength, float spaceLength) {
        CompositeImage composite = new CompositeImage();
        Texture lineTexture = game.getAssetManager().get(GameConstants.UI_BG_SIMPLE, Texture.class);
        float dist = GameConstants.distBetween(x1, x2, y1, y2);
        float angle = GameConstants.angleBetween(x1, x2, y1, y2);
        double rad = Math.atan2(x2 - x1, y2 - y1);

        int numSegments = (int) (dist / (dashLength + spaceLength));
        for (int i = 0; i < numSegments; i++) {
            Image rangeImage = new Image();
            rangeImage.setTouchable(Touchable.disabled);
            Sprite sp = new Sprite(lineTexture);
            sp.setColor(color);
            rangeImage.setOrigin(rangeImage.getImageWidth() / 2, rangeImage.getImageHeight());
            rangeImage.setDrawable(new SpriteDrawable(sp));
            rangeImage.setBounds((float) (x1 + i * Math.sin(rad) * (dashLength + spaceLength)), (float) (y1 - lineWidth
                    / 2 + i * Math.cos(rad) * (dashLength + spaceLength)), lineWidth, dashLength);
            rangeImage.rotateBy((-1) * angle);
            composite.add(rangeImage);
        }
        return composite;
    }

    public CompositeImage drawDashedLine(IntPoint begin, IntPoint end, float lineWidth, Color color, float dashLength,
            float spaceLength) {
        float x1 = begin.x * GamePreferences.spriteSize;
        float x2 = end.x * GamePreferences.spriteSize;
        float y1 = begin.y * GamePreferences.spriteSize;
        float y2 = end.y * GamePreferences.spriteSize;

        x1 += GamePreferences.spriteSize / 2;
        x2 += GamePreferences.spriteSize / 2;
        y1 += GamePreferences.spriteSize / 2;
        y2 += GamePreferences.spriteSize / 2;

        return drawDashedLine(x1, x2, y1, y2, lineWidth, color, dashLength, spaceLength);
    }

    public SpriteDrawable getTintedDrawable(String path, Color color) {
        Texture texture = game.getAssetManager().get(path);
        texture.setFilter(game.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
        TextureRegion dr = new TextureRegion(texture);
        Sprite sp = new Sprite(dr);
        sp.setColor(color);
        SpriteDrawable sd = new SpriteDrawable(sp);
        return sd;
    }

    public void setSubMenu(int subMenu) {
        this.subMenu = subMenu;
    }

    public int getSubMenu() {
        return subMenu;
    }
}
