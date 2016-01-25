package com.blotunga.bote.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.ui.screens.UniverseRenderer;

public class UIButtonListeners extends ClickListener {
    private Class<?> screenClass;

    public UIButtonListeners(Class<?> screenClass) {
        this.screenClass = screenClass;
    }

    @Override
    public void clicked(InputEvent event, float x, float y) {
        TextButton button = (TextButton) event.getListenerActor();
        if (!button.isDisabled()) {
            final ScreenManager manager = (ScreenManager) event.getListenerActor().getUserObject();
            Gdx.app.postRunnable(new Runnable() {
                @Override
                public void run() {
                    DefaultScreen screen = manager.showScreen(screenClass);
                    if (screenClass == UniverseRenderer.class) {
                        boolean clearSelection = !((UniverseRenderer) screen).isShipMove();
                        ((UniverseRenderer) screen).showPlanets(clearSelection);
                    }
                }
            });
        }
    }

    static class EndTurnButtonListener extends ClickListener {
        @Override
        public void clicked(InputEvent event, float x, float y) {
            TextButton button = (TextButton) event.getListenerActor();
            ScreenManager manager = (ScreenManager) button.getUserObject();
            if(!manager.processingTurn()) {
                manager.setProcessingTurn(true);
                manager.getUniverseMap().processTurn();
                manager.setProcessingTurn(false);
                Gdx.graphics.requestRendering();
            }
        }
    }
}