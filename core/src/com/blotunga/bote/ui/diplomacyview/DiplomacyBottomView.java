package com.blotunga.bote.ui.diplomacyview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;

public class DiplomacyBottomView {
    private Skin skin;
    private Major playerRace;
    private Color normalColor;
    private Color markColor;
    private Table bottomTable;

    public DiplomacyBottomView(ScreenManager manager, Stage stage, float xOffset) {
        this.skin = manager.getSkin();
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor = playerRace.getRaceDesign().clrListMarkTextColor;

        bottomTable = new Table();
        bottomTable.align(Align.left);
        Rectangle rect = GameConstants.coordsToRelative(40, 170, 915, 150);
        bottomTable.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(bottomTable);
        bottomTable.setVisible(false);
    }

    public void show() {
        show("", "");
    }

    public void show(String headline, String text) {
        bottomTable.clear();
        float headHeight = GameConstants.hToRelative(30);
        if (headline.isEmpty())
            headline = StringDB.getString("NO_DIPLOMATIC_NEWS");
        Label head = new Label(headline, skin, "xlFont", markColor);
        bottomTable.add(head).align(Align.topLeft).height((int) headHeight);
        bottomTable.row();

        Label txt = new Label(text, skin, "normalFont", normalColor);
        txt.setWrap(true);
        bottomTable.add(txt).width((int) bottomTable.getWidth()).height((int) (bottomTable.getHeight() - headHeight));
        bottomTable.setVisible(true);
    }

    public void hide() {
        bottomTable.setVisible(false);
    }
}
