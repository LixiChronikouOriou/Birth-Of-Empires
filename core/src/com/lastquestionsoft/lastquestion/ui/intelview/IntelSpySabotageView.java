package com.lastquestionsoft.lastquestion.ui.intelview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.utils.ArrayMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.intel.Intelligence;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.utils.PercentageWidget;
import com.lastquestionsoft.lastquestion.utils.ValueChangedEvent;

public class IntelSpySabotageView implements ValueChangedEvent {
    private ResourceManager manager;
    private Skin skin;
    private Major playerRace;
    private Table assignTable;
    private Color normalColor;
    private TextureAtlas symbolAtlas;
    private Table globalAssign;
    private Table nameTable;

    public IntelSpySabotageView(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        this.manager = manager;
        this.skin = skin;
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        symbolAtlas = manager.getAssetManager().get("graphics/symbols/symbols.pack");

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(200, 805, 800, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
        nameTable.setVisible(false);

        globalAssign = new Table();
        rect = GameConstants.coordsToRelative(70, 562, 995, 40);
        globalAssign.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        globalAssign.align(Align.left);
        globalAssign.setSkin(skin);
        stage.addActor(globalAssign);
        globalAssign.setVisible(false);

        assignTable = new Table();
        rect = GameConstants.coordsToRelative(315, 450, 400, 400);
        assignTable.setBounds((int)(rect.x  + xOffset), (int)(rect.y + yOffset), (int)rect.width, (int)rect.height);
        assignTable.align(Align.left);
        assignTable.setSkin(skin);
        stage.addActor(assignTable);
        assignTable.setVisible(false);
    }
    public void show(int type, String selectedRace) {
    	if(selectedRace.equals(playerRace.getRaceId()))
    		selectedRace = "";
    	ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
    	if(selectedRace.equals("")) {
    		for(int i = 0; i < majors.size; i++) {
    			String majorID = majors.getKeyAt(i);
    			if(!majorID.equals(playerRace.getRaceId()) && playerRace.isRaceContacted(majorID)) {
    				selectedRace = majorID;
    				break;
    			}
    		}
    	}
        nameTable.clear();
        String text = StringDB.getString("SECURITY") + " - ";
        text += type == 0 ? StringDB.getString("SPY") : StringDB.getString("SABOTAGE");
        nameTable.add(text, "hugeFont", normalColor);
        nameTable.setVisible(true);

    	globalAssign.clear();
        assignTable.clear();

        float lheight = GameConstants.hToRelative(30);
        float lpad = GameConstants.wToRelative(4);
        float lwidth = Math.round(GameConstants.wToRelative(14))-(int)lpad;
    	if(!selectedRace.equals("")) {
	    	Texture texture = manager.getAssetManager().get("graphics/ui/line.png");
	        texture.setFilter(TextureFilter.Linear, TextureFilter.Linear); //for some reason Linear filtering looks better for these than mipmaps
			TextureRegion dr = new TextureRegion(texture);

			text = StringDB.getString("INTEL_RESERVE") + ":";
	    	globalAssign.add(text, "largeFont", normalColor).width(GameConstants.wToRelative(140));
	    	Intelligence intel = playerRace.getEmpire().getIntelligence();

	    	int store = 100;
	    	for(int i = 0; i < 4; i++)
	    		store -= (type == 0) ? intel.getAssignment().getSpyPercentages(selectedRace, i) : intel.getAssignment().getSabotagePercentages(selectedRace, i);

	    	PercentageWidget internalSec = new PercentageWidget(8 + type, skin, lwidth, lheight, lpad, 50, 0, 100, store, dr, this);
	    	globalAssign.add(internalSec.getWidget()).width(GameConstants.hToRelative(803));
	        text = "" + store + "%";
	        Label label = new Label(text, skin, "largeFont", normalColor);
	        label.setAlignment(Align.right);
	    	globalAssign.add(label).width(GameConstants.hToRelative(52));
	    	globalAssign.setVisible(true);

	    	//TODO:
	        assignTable.setVisible(true);
    	}
    }
    public void hide() {
        assignTable.setVisible(false);
        nameTable.setVisible(false);
        globalAssign.setVisible(false);
    }
	@Override
	public void valueChanged(int typeID, int value) {
		if(typeID % 2 == 0) { //SPY
			if(typeID / 2 < 4) { //econ/sci etc.

			} else { // store

			}
		} else { //SABOTAGE
			if(typeID / 2 < 4) { //econ/sci etc.

			} else { // store

			}
		}
	}
}
