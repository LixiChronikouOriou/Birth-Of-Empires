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
