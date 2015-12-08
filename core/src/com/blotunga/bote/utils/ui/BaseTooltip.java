package com.blotunga.bote.utils.ui;

/*******************************************************************************
 * Copyright 2015 See AUTHORS file.
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *   http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Container;

/** A listener that shows a tooltip actor when another actor is hovered over with the mouse.
 * @author Nathan Sweet */
public abstract class BaseTooltip<T extends Actor> {
    protected static Vector2 tmp = new Vector2();

    private final TooltipManager manager;
    final Container<T> container;
    boolean instant;

    boolean always;
    Actor targetActor;
    private EventListener listener;

    /** @param contents May be null. */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public BaseTooltip (T contents) {
        this.manager = TooltipManager.getInstance();

        container = new Container(contents) {
            public void act (float delta) {
                super.act(delta);
                if (targetActor != null && targetActor.getStage() == null) remove();
            }
        };
        container.setTouchable(Touchable.disabled);
        container.pack();
        listener = createListener();
    }

    protected abstract EventListener createListener ();

    public TooltipManager getManager () {
        return manager;
    }

    public Container<T> getContainer () {
        return container;
    }

    public EventListener getListener () {
        return listener;
    }

    public void setListener (EventListener eventListener) {
        this.listener = eventListener;
    }

    public void setActor (T contents) {
        container.setActor(contents);
        container.pack();
    }

    public T getActor () {
        return container.getActor();
    }

    public void setTargetActor (Actor actor) {
        this.targetActor = actor;
    }

    public Actor getTargetActor () {
        return targetActor;
    }

    /** If true, this tooltip is shown without delay when hovered. */
    public void setInstant (boolean instant) {
        this.instant = instant;
    }

    public boolean isInstant () {
        return instant;
    }

    /** If true, this tooltip is shown even when tooltips are not {@link TooltipManager#enabled}. */
    public void setAlways (boolean always) {
        this.always = always;
    }

    public boolean isAlways () {
        return always;
    }

    public void hide () {
        manager.hide(this);
    }

}