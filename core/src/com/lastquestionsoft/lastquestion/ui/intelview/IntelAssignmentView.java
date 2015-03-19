package com.lastquestionsoft.lastquestion.ui.intelview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.intel.Intelligence;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.utils.PercentageWidget;
import com.lastquestionsoft.lastquestion.utils.ValueChangedEvent;

public class IntelAssignmentView implements ValueChangedEvent {
    private Skin skin;
    private Stage stage;
    private ScreenManager manager;
    private Major playerRace;
    private Color normalColor;
    private Table nameTable;
    private Table globalAssign;

    public IntelAssignmentView(final ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        this.manager = manager;
        this.stage = stage;
        this.skin = skin;
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(200, 805, 800, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
        String s = StringDB.getString("SECURITY") + " - " + StringDB.getString("SECURITY_HEADQUARTERS");
        nameTable.add(s, "hugeFont", normalColor);
        nameTable.setVisible(false);

        globalAssign = new Table();
        rect = GameConstants.coordsToRelative(70, 562, 995, 40);
        globalAssign.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        globalAssign.align(Align.left);
        globalAssign.setSkin(skin);
        stage.addActor(globalAssign);
        globalAssign.setVisible(false);
    }
    public void show() {
    	nameTable.setVisible(true);

    	globalAssign.clear();
    	Texture texture = manager.getAssetManager().get("graphics/ui/line.png");
        texture.setFilter(TextureFilter.Linear, TextureFilter.Linear); //for some reason Linear filtering looks better for these than mipmaps
		TextureRegion dr = new TextureRegion(texture);

    	globalAssign.add(StringDB.getString("INNER_SECURITY") + ":", "largeFont", normalColor).width(GameConstants.wToRelative(140));
    	Intelligence intel = playerRace.getEmpire().getIntelligence();
    	int innerSecurityPerc = intel.getAssignment().getInnerSecurityPercentage();
		float lheight = GameConstants.hToRelative(30);
        float lpad = GameConstants.wToRelative(4);
        float lwidth = Math.round(GameConstants.wToRelative(14))-(int)lpad;

    	PercentageWidget internalSec = new PercentageWidget(12, skin, lwidth, lheight, lpad, 50, 0, 100, innerSecurityPerc, dr, this);
    	globalAssign.add(internalSec.getWidget()).width(GameConstants.hToRelative(803));
        Label label = new Label("" + innerSecurityPerc + "%", skin, "largeFont", normalColor);
        label.setAlignment(Align.right);
    	globalAssign.add(label).width(GameConstants.hToRelative(52));
    	globalAssign.setVisible(true);
    }
    public void hide() {
    	nameTable.setVisible(false);
    	globalAssign.setVisible(false);
    }
	@Override
	public void valueChanged(int typeID, int value) {
		// TODO Auto-generated method stub

	}
}
