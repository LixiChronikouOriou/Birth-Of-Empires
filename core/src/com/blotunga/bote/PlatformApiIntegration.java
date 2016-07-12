package com.blotunga.bote;

import com.blotunga.bote.achievements.AchievementsList;

public interface PlatformApiIntegration {
    public enum PlatformType {
        PlatformGoogle("googlesignin", true, "Sign in with Google"),
        PlatformAmazon("", false, ""),
        PlatformStandalone("", false, "");

        String image;
        boolean ninePatch;
        String loginText;
        PlatformType(String image, boolean ninePatch, String loginText) {
            this.image = image;
            this.ninePatch = ninePatch;
            this.loginText = loginText;
        }

        public String getImageName() {
            return image;
        }

        public boolean isNinePatch() {
            return ninePatch;
        }

        public String getExtension() {
            return ninePatch ? ".9.png" : ".png";
        }

        public String getLoginText() {
            return loginText;
        }
    }

    public void signIn();
    public void signOut(); //explicite is false by default
    public void signOut(boolean explicite);
    public boolean isConnected();
    public void rateGame();
    public void unlockAchievement(AchievementsList achievement);
    public void incrementAchievement(AchievementsList achievement, int value);
    public void showAchievements();
    public boolean networkAvailable();
    public PlatformType getPlatformType();
    public void setCallback(PlatformCallback callback);
}
