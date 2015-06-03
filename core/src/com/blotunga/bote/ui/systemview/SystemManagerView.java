package com.blotunga.bote.ui.systemview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.WorkerType;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.starsystem.StarSystem;
import com.blotunga.bote.starsystem.SystemManager;
import com.blotunga.bote.utils.PercentageWidget;
import com.blotunga.bote.utils.ValueChangedEvent;

public class SystemManagerView implements ValueChangedEvent{
	private Skin skin;
	private Major playerRace;
	private Color normalColor;
	private Color markColor;
    private StarSystem starSystem;
	private TextureRegion lineDrawable;
    private Table nameTable;
    private Table activateManagerTable;
    private Table bombardTable;
    private Table workersDistributionTable;
    
	public SystemManagerView(ScreenManager manager, Stage stage, Skin skin, Rectangle position) {
		this.skin = skin;
    	playerRace = manager.getRaceController().getPlayerRace();
    	normalColor = playerRace.getRaceDesign().clrNormalText;
    	markColor = playerRace.getRaceDesign().clrListMarkTextColor;
    	float xOffset = position.getWidth();
		lineDrawable = new TextureRegion(manager.getAssetManager().get("graphics/ui/line.png", Texture.class));

		nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(285, 800, 602, 60);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        nameTable.setVisible(false);
        stage.addActor(nameTable);
        
        activateManagerTable = new Table();
        rect = GameConstants.coordsToRelative(65, 690, 250, 30);
        activateManagerTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        activateManagerTable.setVisible(false);
        stage.addActor(activateManagerTable);

        bombardTable = new Table();
        rect = GameConstants.coordsToRelative(325, 690, 280, 30);
        bombardTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        bombardTable.setVisible(false);
        stage.addActor(bombardTable);

        workersDistributionTable = new Table();
        workersDistributionTable.align(Align.topLeft);
        rect = GameConstants.coordsToRelative(65, 655, 540, 490);
        workersDistributionTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        workersDistributionTable.setVisible(false);
        stage.addActor(workersDistributionTable);
	}
	public void show() {
    	nameTable.clear();
    	nameTable.add(String.format("%s %s", StringDB.getString("SYSTEM_MANAGER_MENUE"), starSystem.getName()), "hugeFont", normalColor);
    	nameTable.setVisible(true);

    	activateManagerTable.clear();
        String text = StringDB.getString("SYSTEM_MANAGER");
        Label label = new Label(text, skin, "normalFont", normalColor);
        activateManagerTable.add(label).align(Align.left).width(GameConstants.wToRelative(120));

        TextButtonStyle smallButtonStyle = new TextButtonStyle(skin.get("small-buttons", TextButtonStyle.class));
        TextButton button = new TextButton("", smallButtonStyle);
    	String onOff = StringDB.getString(!starSystem.getManager().isActive() ? "ON" : "OFF");
    	button.setText(onOff);
        button.addListener(new ClickListener() {
            @Override
			public void clicked(InputEvent event, float x, float y) {
            	starSystem.getManager().setActive(!starSystem.getManager().isActive());
            	show();
            }
        });
    	activateManagerTable.add(button).align(Align.right).width(GameConstants.wToRelative(130));
    	activateManagerTable.setVisible(true);

    	bombardTable.clear();
        text = StringDB.getString("BOMBARD_WARNING_CHECK");
        label = new Label(text, skin, "normalFont", normalColor);
        bombardTable.add(label).align(Align.left).width(GameConstants.wToRelative(150));

        button = new TextButton("", smallButtonStyle);
    	onOff = StringDB.getString(!starSystem.getManager().isBombWarning() ? "ON" : "OFF");
    	button.setText(onOff);
    	button.setDisabled(!starSystem.getManager().isActive());
        button.addListener(new ClickListener() {
            @Override
			public void clicked(InputEvent event, float x, float y) {
            	if(!((TextButton)event.getListenerActor()).isDisabled()) {
            		starSystem.getManager().setBombWarning(!starSystem.getManager().isBombWarning());
            		show();
            	}
            }
        });
        bombardTable.add(button).align(Align.right).width(GameConstants.wToRelative(130));
        bombardTable.setVisible(true);

        workersDistributionTable.clear();
        text = StringDB.getString("WORKER_DISTRIBUTION");
        label = new Label(text, skin, "normalFont", markColor);
        float vPad = GameConstants.hToRelative(5);
        workersDistributionTable.add(label).align(Align.left).height(GameConstants.hToRelative(30)).spaceBottom(vPad);
        workersDistributionTable.row();
        ButtonStyle bs = new ButtonStyle();
        for(int i = WorkerType.INDUSTRY_WORKER.getType(); i < WorkerType.ALL_WORKER.getType(); i++) {
        	WorkerType wt = WorkerType.fromWorkerType(i);
            Button btn = new Button(bs);
            text = StringDB.getString(wt.getDBString());
            label = new Label(text, skin, "normalFont", normalColor);
            btn.add(label).width(GameConstants.wToRelative(70)).align(Align.left);
            int prio = starSystem.getManager().getPriority(wt);
            text = "" + prio;
            if(prio == SystemManager.min_priority)
            	text = StringDB.getString("NONE");
            else if(prio == SystemManager.max_priority)
            	text = StringDB.getString("FILL_ALL");
            label = new Label(text, skin, "normalFont", normalColor);
            btn.add(label).width(GameConstants.wToRelative(70)).align(Align.left);
            float widgetWidth = GameConstants.wToRelative(12);
            float widgetHeight = GameConstants.hToRelative(30);
            float pad = GameConstants.wToRelative(4);
            PercentageWidget widget = new PercentageWidget(i, skin, widgetWidth, widgetHeight, pad, SystemManager.max_priority/2, SystemManager.min_priority, SystemManager.max_priority, prio, lineDrawable, this, !starSystem.getManager().isActive());
            btn.add(widget.getWidget());
            workersDistributionTable.add(btn).spaceBottom(vPad);
            workersDistributionTable.row();
        }
        workersDistributionTable.setVisible(true);
	}
	public void hide() {
		nameTable.setVisible(false);
		activateManagerTable.setVisible(false);
		bombardTable.setVisible(false);
		workersDistributionTable.setVisible(false);
	}
    public void setStarSystem(StarSystem ss) {
    	starSystem = ss;
    }
	@Override
	public void valueChanged(int typeID, int value) {
		if(starSystem.getManager().isActive()) {
			if(typeID < WorkerType.ALL_WORKER.getType()) {
				WorkerType wt = WorkerType.fromWorkerType(typeID);
				starSystem.getManager().setPriority(wt, value);
			}
			show();
		}
	}
}
