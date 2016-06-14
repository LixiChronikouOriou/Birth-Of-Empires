package com.blotunga.bote.achievements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.AlphaAction;
import com.badlogic.gdx.scenes.scene2d.actions.MoveByAction;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.utils.Timer.Task;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.constants.GameConstants;

public class AchievementManager {
    private ResourceManager game;
    private Array<Achievement> scheduledAchievements;

    public AchievementManager(ResourceManager game) {
        this.game = game;
        scheduledAchievements = new Array<Achievement>();
    }

    public void unlockAchievement(Achievement achievement) {
        if (!achievement.getType().isUnlocked(game.getGameSettings().achievements[achievement.getType().ordinal()])) {
            game.getGameSettings().achievements[achievement.getType().ordinal()] = achievement.getType().getValue();
            scheduleAchievement(achievement);
        }
        game.getGoogleApiIntegration().unlockAchievement(achievement.getType());
    }

    public void incrementAchievement(Achievement achievement, int value) {
        if (!achievement.getType().isUnlocked(game.getGameSettings().achievements[achievement.getType().ordinal()])) {
            game.getGameSettings().achievements[achievement.getType().ordinal()] += value;
            if (achievement.getType().isUnlocked(value))
                scheduleAchievement(achievement);
        }
        game.getGoogleApiIntegration().incrementAchievement(achievement.getType(), value);
    }

    private void scheduleAchievement(Achievement achievement) {
        scheduledAchievements.add(achievement);
    }

    public void popupAchievements(final Stage stage) {
        if (Gdx.app.getType() == ApplicationType.Android)
            return;//FIXME: hack because resources are not yet uploaded
        for (int i = 0; i < scheduledAchievements.size; i++) {
            final Achievement achievement = scheduledAchievements.get(i);
            Rectangle rect = GameConstants.coordsToRelative(250, 100, 940, 100);
            final Table container = new Table();
            Sprite sp = new Sprite(new TextureRegion(game.loadTextureImmediate(GameConstants.UI_BG_SIMPLE)));
            sp.setColor(new Color(0.0f, 0.0f, 0.0f, 0.8f));
            container.setBackground(new SpriteDrawable(sp));
            container.setBounds(rect.x, rect.y, rect.width, rect.height);
            float itemHeight = GameConstants.wToRelative(50);
            Skin skin = game.getSkin();
            Color normalColor = game.getRaceController().getPlayerRace().getRaceDesign().clrSecondText;
            Color color = game.getRaceController().getPlayerRace().getRaceDesign().clrNormalText;
            container.clear();
            Label label = new Label("Achievement unlocked!", skin, "hugeFont", normalColor);
            container.add(label);
            container.row();
            Table table = new Table();
            Image image = new Image(game.loadTextureImmediate(achievement.getType().getImgPath()));
            table.add(image).height(itemHeight).width(itemHeight);
            label = new Label(achievement.getName(), skin, "xlFont", color);
            table.add(label).width(GameConstants.wToRelative(300)).spaceLeft(GameConstants.wToRelative(10));
            label = new Label(achievement.getDescription(), skin, "xlFont", color);
            label.setWrap(true);
            table.add(label).width(GameConstants.wToRelative(580));
            container.add(table);
            final float duration = 3f;
            Task startTask = new Task() {
                @Override
                public void run() {
                    stage.addActor(container);
                    AlphaAction actionFadeOut = new AlphaAction();
                    actionFadeOut.setActor(container);
                    actionFadeOut.setAlpha(0.0f);
                    actionFadeOut.setDuration(duration);
                    MoveByAction actionMoveUp = new MoveByAction();
                    actionMoveUp.setActor(container);
                    actionMoveUp.setAmountY(GameConstants.hToRelative(150));
                    actionMoveUp.setDuration(duration);
                    container.addAction(actionFadeOut);
                    container.addAction(actionMoveUp);
                }
            };
            Timer.schedule(startTask, duration * i);
            Task clearTask = new Task() {
                @Override
                public void run() {
                    container.remove();
                    Gdx.graphics.requestRendering();
                    if (AchievementManager.this.game.getAssetManager().isLoaded(achievement.getType().getImgPath()))
                        AchievementManager.this.game.getAssetManager().unload(achievement.getType().getImgPath());
                }
            };
            Timer.schedule(clearTask, duration * (i + 1));
        }
        scheduledAchievements.clear();
    }
}
