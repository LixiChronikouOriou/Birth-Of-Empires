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
