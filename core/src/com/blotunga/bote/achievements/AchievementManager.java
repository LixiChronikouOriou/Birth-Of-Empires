package com.blotunga.bote.achievements;

import com.blotunga.bote.ResourceManager;

public class AchievementManager {
    private ResourceManager game;

    public AchievementManager(ResourceManager game) {
        this.game = game;
    }

    public void unlockAchievement(Achievement achievement) {
        game.getGameSettings().achievements[achievement.getType().ordinal()] = achievement.getType().getValue(); 
    }

    public void setAchievementValue(Achievement achievement, int value) {
        game.getGameSettings().achievements[achievement.getType().ordinal()] = value;
    }
}
