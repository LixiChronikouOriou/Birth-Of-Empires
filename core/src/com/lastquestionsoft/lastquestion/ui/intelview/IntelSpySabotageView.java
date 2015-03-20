package com.lastquestionsoft.lastquestion.ui.intelview;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.races.Major;

public class IntelSpySabotageView {
    private ResourceManager manager;
    private Major playerRace;
    private Table assignTable;
    private TextureAtlas symbolAtlas;

    public IntelSpySabotageView(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        this.manager = manager;
        playerRace = manager.getRaceController().getPlayerRace();
        symbolAtlas = manager.getAssetManager().get("graphics/symbols/symbols.pack");
        assignTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(20, 500, 85, 440);
        assignTable.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        assignTable.align(Align.left);
        assignTable.setSkin(skin);
        stage.addActor(assignTable);
        assignTable.setVisible(false);
    }
    public void show(int type, String selectedRace) {
        assignTable.clear();
        assignTable.setVisible(true);
    }
    public void hide() {
        assignTable.setVisible(false);
    }
}
