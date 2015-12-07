package com.blotunga.bote.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.AlphaAction;
import com.badlogic.gdx.scenes.scene2d.actions.RepeatAction;
import com.badlogic.gdx.scenes.scene2d.actions.SequenceAction;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.blotunga.bote.DefaultScreen;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.ui.screens.FleetScreen;
import com.blotunga.bote.ui.screens.OptionsScreen;
import com.blotunga.bote.ui.screens.ShipDesignScreen;
import com.blotunga.bote.ui.screens.TradeScreen;
import com.blotunga.bote.ui.screens.TransportScreen;
import com.blotunga.bote.ui.screens.TutorialScreen;
import com.blotunga.bote.ui.screens.UniverseRenderer;

public class HelpWidget implements Disposable {
    public interface HelpCallback {
        public void wasshown(int which);
    }

    private Image helpImage;
    private Texture helpTexture;
    private DefaultScreen parent;
    private RepeatAction repeater;

    public HelpWidget(final ScreenManager screenManager, Rectangle rect, DefaultScreen parent, Stage stage) {
        this(screenManager, rect, parent, stage, null);
    }

    public HelpWidget(final ScreenManager screenManager, Rectangle rect, final DefaultScreen parent, Stage stage, final HelpCallback callback) {
        this.parent = parent;
        helpTexture = new Texture(Gdx.files.internal("ui/question.png"), true);
        helpTexture.setFilter(screenManager.useMipMaps() ? TextureFilter.MipMapLinearLinear : TextureFilter.Linear, TextureFilter.Linear);
        Sprite sp = new Sprite(helpTexture);
        sp.setColor(Color.YELLOW);
        SpriteDrawable drawable = new SpriteDrawable(sp);
        helpImage = new Image(drawable);
        helpImage.setVisible(true);
        helpImage.setBounds(rect.x, rect.y, rect.width, rect.height);
        helpImage.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                screenManager.showScreen(TutorialScreen.class, false);
                if ((callback != null) && (parent instanceof UniverseRenderer)) {
                    if(screenManager.getUniverseMap().getRenderer().getRightSideBar().isStarSystemShown())
                        callback.wasshown(0);
                    else
                        callback.wasshown(1);
                }

                stopFadeIn();
                return false;
            }
        });

        stage.addActor(helpImage);
        helpImage.setVisible(shouldBeVisible());

        AlphaAction actionFadeOut = new AlphaAction();
        actionFadeOut.setAlpha(0.1f);
        actionFadeOut.setDuration(2f);
        AlphaAction actionFadeIn = new AlphaAction();
        actionFadeIn.setAlpha(1f);
        actionFadeIn.setDuration(2f);
        SequenceAction sequence = new SequenceAction();
        sequence.addAction(Actions.delay(2f));
        sequence.addAction(actionFadeOut);
        sequence.addAction(Actions.delay(2f));
        sequence.addAction(actionFadeIn);
        repeater = new RepeatAction();
        repeater.setAction(sequence);
        repeater.setCount(RepeatAction.FOREVER);
        helpImage.addAction(repeater);
    }

    public boolean shouldBeVisible() {
        return !(parent instanceof TutorialScreen)
                && !(parent instanceof OptionsScreen)
                && !(parent instanceof TradeScreen)
                && !(parent instanceof TransportScreen)
                && !(parent instanceof FleetScreen)
                && !(parent instanceof ShipDesignScreen);
    }

    public void stopFadeIn() {
        repeater.finish();
    }

    public void startFadeIn() {
        repeater.restart();
    }

    @Override
    public void dispose() {
        helpTexture.dispose();
    }
}
