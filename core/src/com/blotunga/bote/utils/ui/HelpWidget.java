package com.blotunga.bote.utils.ui;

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
import com.blotunga.bote.constants.TutorialType;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.ui.screens.DiplomacyScreen;
import com.blotunga.bote.ui.screens.EmpireScreen;
import com.blotunga.bote.ui.screens.FleetScreen;
import com.blotunga.bote.ui.screens.IntelScreen;
import com.blotunga.bote.ui.screens.MainMenu;
import com.blotunga.bote.ui.screens.OptionsScreen;
import com.blotunga.bote.ui.screens.ResearchScreen;
import com.blotunga.bote.ui.screens.ShipDesignScreen;
import com.blotunga.bote.ui.screens.SystemBuildScreen;
import com.blotunga.bote.ui.screens.TradeScreen;
import com.blotunga.bote.ui.screens.TransportScreen;
import com.blotunga.bote.ui.screens.TutorialScreen;

public class HelpWidget implements Disposable {
    private Image helpImage;
    private Texture helpTexture;
    private DefaultScreen parent;
    private RepeatAction repeater;
    private TutorialType type;

    public HelpWidget(final ScreenManager screenManager, Rectangle rect, final DefaultScreen parent, Stage stage) {
        this.parent = parent;
        initType();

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
                screenManager.getGameSettings().tutorialSeen[type.getType()] = true;
                stopFadeIn();
                screenManager.setView(ViewTypes.TUTORIAL_SCREEN, false);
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
        repeater.setCount(20);
        helpImage.addAction(repeater);
        if(screenManager.getGameSettings().tutorialSeen[type.getType()])
            repeater.finish();
    }

    private void initType() {
        type = TutorialType.TGALAXYMAP; //set type initially to this
        if (parent instanceof SystemBuildScreen)
            type = TutorialType.TSYSTEMBUILDMENU;
        else if (parent instanceof ResearchScreen)
            type = TutorialType.TRESEARCHMENU;
        else if (parent instanceof DiplomacyScreen)
            type = TutorialType.TDIPLOMACYMENU;
        else if (parent instanceof EmpireScreen)
            type = TutorialType.TEMPIREMENU;
        else if (parent instanceof IntelScreen)
            type = TutorialType.TINTELMENU;
        else if (parent instanceof ResearchScreen)
            type = TutorialType.TRESEARCHMENU;
        else if (parent instanceof MainMenu)
            type = TutorialType.TINITIALSETTINGS;
    }

    public void setType(TutorialType type) {
        this.type = type;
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

    public void hide() {
        helpImage.setVisible(false);
    }

    public void show() {
        helpImage.setVisible(true);
    }

    @Override
    public void dispose() {
        helpTexture.dispose();
    }
}
