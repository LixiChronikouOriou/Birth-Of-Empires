package com.blotunga.bote.utils.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;

public class Tooltip<T extends Actor> extends BaseTooltip<T> {

    public Tooltip (T contents) {
        super(contents);
    }

    @Override
    protected EventListener createListener () {
        return new InputListener() {
            public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
                if (isInstant()) {
                    getContainer().toFront();
                    return false;
                }
                getManager().touchDown(Tooltip.this);
                return false;
            }

            public boolean mouseMoved (InputEvent event, float x, float y) {
                if (getContainer().hasParent())
                    return false;
                setContainerPosition(event.getListenerActor(), x, y);
                return true;
            }

            public void enter (InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer != -1)
                    return;
                if (Gdx.input.isTouched())
                    return;
                Actor actor = event.getListenerActor();
                if (fromActor != null && fromActor.isDescendantOf(actor))
                    return;
                setContainerPosition(actor, x, y);
                getManager().enter(Tooltip.this);
            }

            public void exit (InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (toActor != null && toActor.isDescendantOf(event.getListenerActor()))
                    return;
                hide();
            }

            @Override
            public void touchUp (InputEvent event, float x, float y, int pointer, int button) {

            }
        };
    }

    protected void setContainerPosition (Actor actor, float x, float y) {
        setTargetActor(actor);
        Stage stage = actor.getStage();
        if (stage == null) return;

        float offsetX = getManager().offsetX, offsetY = getManager().offsetY, dist = getManager().edgeDistance;
        Vector2 point = actor.localToStageCoordinates(tmp.set(x + offsetX, y - offsetY - getContainer().getHeight()));
        if (point.y < dist) point = actor.localToStageCoordinates(tmp.set(x + offsetX, y + offsetY));
        if (point.x < dist) point.x = dist;
        if (point.x + getContainer().getWidth() > stage.getWidth() - dist) point.x = stage.getWidth() - dist - getContainer().getWidth();
        if (point.y + getContainer().getHeight() > stage.getHeight() - dist) point.y = stage.getHeight() - dist - getContainer().getHeight();
        getContainer().setPosition(point.x, point.y);

        point = actor.localToStageCoordinates(tmp.set(actor.getWidth() / 2, actor.getHeight() / 2));
        point.sub(getContainer().getX(), getContainer().getY());
        getContainer().setOrigin(point.x, point.y);
    }
}