package com.blotunga.bote.desktop;

import com.blotunga.bote.PlatformApiIntegration;
import com.blotunga.bote.achievements.AchievementsList;

public class DesktopPlatformApiIntegration implements PlatformApiIntegration {

    @Override
    public void signIn() {
    }

    @Override
    public void signOut() {
    }

    @Override
    public void signOut(boolean explicite) {
    }

    @Override
    public boolean isConnected() {
        return false;
    }

    @Override
    public void rateGame() {
        System.out.println("Rate game");
    }

    @Override
    public void unlockAchievement(AchievementsList achievement) {
        System.out.println("Unlock achievement " + achievement);
    }

    @Override
    public void incrementAchievement(AchievementsList achievement, int value) {
    }

    @Override
    public void showAchievements() {
    }

    @Override
    public PlatformType getPlatformType() {
       return PlatformType.PlatformStandalone;
    }
}
