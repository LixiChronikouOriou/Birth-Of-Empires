package com.blotunga.bote;

import com.blotunga.bote.achievements.AchievementsList;

public interface GoogleApiIntegration {
    public void signIn();
    public void signOut(); //explicite is false by default
    public void signOut(boolean explicite);
    public boolean isConnected();
    public void rateGame();
    public void unlockAchievement(AchievementsList achievement);
    public void incrementAchievement(AchievementsList achievement, int value);
    public void showAchievements();
//    public void submitScore(int highScore);
//    public void showAchievement();
//    public void showScore();
//    public boolean isSignedIn();
}
