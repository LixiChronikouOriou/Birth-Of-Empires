package com.blotunga.bote.utils.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.utils.Timer.Task;

public class LongPressTooltip<T extends Actor> extends BaseTooltip<T> {
    private boolean longPressFired;
    private Actor actor;
    private float x, y;
    private boolean touchedUp;
    
    public LongPressTooltip (T contents) {
        super(contents);
    }

    private final Task longPressTask = new Task() {
        @Override
        public void run() {
            if (!longPressFired) {
                setContainerPosition(actor, x, y);
                getManager().enter(LongPressTooltip.this);
                longPressFired = true;
                if(!hideTask.isScheduled())
                    Timer.schedule(hideTask, getManager().initialTime);
            }
        }
    };

    final Task hideTask = new Task() {
        public void run() {
            if(touchedUp)
                getManager().hide(LongPressTooltip.this);
        }
    };

    @Override
    protected EventListener createListener () {
        return new InputListener() {
            public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
                if (pointer > 1) return false;

                if (pointer == 0) {
                    if (!Gdx.input.isTouched(1)) {
                        getManager().hide(LongPressTooltip.this);
                        longPressFired = false;
                        touchedUp = false;
                        LongPressTooltip.this.x = x;
                        LongPressTooltip.this.y = y;
                        LongPressTooltip.this.actor = event.getListenerActor();
                        if (!longPressTask.isScheduled())
                            Timer.schedule(longPressTask, 1.0f);
                        return true;
                    }
                } else {
                    longPressFired = false;
                    longPressTask.cancel();
                }

                return false;
            }

            @Override
            public void touchUp (InputEvent event, float x, float y, int pointer, int button) {
                longPressTask.cancel();
                touchedUp = true;
                if(!hideTask.isScheduled())
                    Timer.schedule(hideTask, getManager().initialTime + getManager().subsequentTime);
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