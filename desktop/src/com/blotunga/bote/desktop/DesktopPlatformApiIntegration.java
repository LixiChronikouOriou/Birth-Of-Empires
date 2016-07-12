package com.blotunga.bote.desktop;

import com.blotunga.bote.PlatformApiIntegration;
import com.blotunga.bote.PlatformCallback;
import com.blotunga.bote.achievements.AchievementsList;

public class DesktopPlatformApiIntegration implements PlatformApiIntegration {
    private boolean connected = false;

    @Override
    public void signIn() {
        connected = true;
    }

    @Override
    public void signOut() {
        signOut(false);
    }

    @Override
    public void signOut(boolean explicite) {
        connected = false;
    }

    @Override
    public boolean isConnected() {
        return connected;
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

    @Override
    public boolean networkAvailable() {
        return true;
    }

    @Override
    public void setCallback(PlatformCallback callback) {
    }
}
