package com.blotunga.bote.events;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.blotunga.bote.ResourceManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.VictoryType;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;

public class EventVictory extends EventScreen {
    private String winnerRace;
    private VictoryType victoryType;

    public EventVictory(ResourceManager game, String winnerRace, VictoryType victoryType, String imgName) {
        super(game, imgName);
        this.winnerRace = winnerRace;
        this.victoryType = victoryType;
        type = EventScreenType.EVENT_SCREEN_TYPE_VICTORY;
    }

    @Override
    public void show() {
        super.show();
        String type = StringDB.getString(victoryType.getDBName());
        if (game.getMusic() != null) {
            game.getMusic().stop();
            game.getMusic().dispose();
        }
        int gamePoints = game.getStatistics().getGamePoints(playerRace.getRaceId(), game.getCurrentRound(),
                game.getGamePreferences().difficulty.getLevel());
        if (winnerRace.equals(playerRace.getRaceId())) {
            game.setMusic("sounds/VictoryTheme.ogg");
            game.getMusic().setVolume(game.getGameSettings().musicVolume);
            game.getMusic().play();
            headLine = StringDB.getString("VICTORY");
            Rectangle rect = GameConstants.coordsToRelative(0, 740, 1440, 40);
            Table table = new Table();
            table.setSkin(skin);
            table.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
            table.add(StringDB.getString("CONGRATULATIONS"), "xxlFont", normalColor);
            stage.addActor(table);

            gamePoints *= 2; // the winner gets double points
            String starDate = String.format("%s: %.1f", StringDB.getString("STARDATE"), game.getStarDate());
            text = String.format("%s:\n\n%s\n\n%s\n%s\n\n%s %d",
                            StringDB.getString("LOGBOOK_ENTRY"),
                            starDate,
                            StringDB.getString("WE_REACHED_VICTORY_IN_TYPE", false, type),
                            StringDB.getString("BIRTH_OF_THE_EMPIRE_END"),
                            StringDB.getString("REACHED_GAMEPOINTS"),
                            gamePoints);
        } else {
            game.setMusic("sounds/LosingTheme.ogg");
            game.getMusic().setVolume(game.getGameSettings().musicVolume);
            game.getMusic().play();
            headLine = StringDB.getString("DEFEAT");
            Major winner = Major.toMajor(game.getRaceController().getRace(winnerRace));
            String raceName = "?";
            if (winner != null) {
                raceName = winner.getEmpireNameWithArticle();
                raceName = Character.toString(raceName.charAt(0)).toUpperCase() + raceName.substring(1);
            }
            text = String.format("%s\n\n\n%s %d",
                    StringDB.getString("OTHER_REACHED_VICTORY_IN_TYPE", false, raceName, type),
                    StringDB.getString("REACHED_GAMEPOINTS"),
                    gamePoints);
        }

        Rectangle rect = GameConstants.coordsToRelative(0, 810, 1440, 70);
        headLineTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        headLineTable.clear();
        headLineTable.add(headLine, "hugeFont", normalColor);

        rect = GameConstants.coordsToRelative(300, 450, 840, 240);
        Label desc = new Label(text, skin, "xlFont", normalColor);
        desc.setWrap(true);
        desc.setAlignment(Align.center);
        desc.setTouchable(Touchable.disabled);
        desc.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(desc);
    }
}
