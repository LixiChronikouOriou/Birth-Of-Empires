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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;

public class GroupWithScissor extends Group {
    private final Rectangle scissorBounds = new Rectangle();

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (isTransform())
            applyTransform(batch, computeTransform());
        Rectangle widgetAreaBounds = new Rectangle(0, 0, getWidth(), getHeight());
        getStage().calculateScissors(widgetAreaBounds, scissorBounds);

        // Enable scissors for widget area and draw the widget.
        if (ScissorStack.pushScissors(scissorBounds)) {
            drawChildren(batch, parentAlpha);
            ScissorStack.popScissors();
        }

        if (isTransform())
            resetTransform(batch);
    }
}
