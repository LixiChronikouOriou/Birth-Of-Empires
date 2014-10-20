package com.lastquestionsoft.lastquestion.ui.systemview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.WorkerType;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem.SetWorkerMode;


public class WorkerDisplay extends Group {
	private int selectedIndex;
    private ScrollPane workerScroller;
    private Table workerTable;
    private StarSystem starSystem;
    private WorkerType workerType;
    private Skin skin;
    private Major race;

	public WorkerDisplay(Rectangle position, Skin skin, Major race) {
		this.skin = skin;
		this.race = race;
		selectedIndex = -1;
		workerTable = new Table();
		workerTable.setBounds(position.x, position.y, position.width, position.height);
		workerTable.align(Align.left);
		workerTable.debugAll();

		workerScroller = new ScrollPane(workerTable);
		workerScroller.setBounds(position.x, position.y, position.width, position.height);
		this.addActor(workerScroller);
	}
	public void update(StarSystem system, WorkerType wk) {
		starSystem = system;
		workerType = wk;
		int numBuildings = starSystem.getNumberOfWorkBuildings(wk, 0);
		selectedIndex = starSystem.getWorker(wk) - 1;

		float padding = GameConstants.wToRelative(5);
		for(int i = 0; i < numBuildings; i++) {
			TextButtonStyle style = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
			Color offlineColor = new Color(42/255.0f,46/255.0f,30/255.0f, 1.0f);
			style.up = skin.newDrawable("workerdrawable", offlineColor);
			style.down = skin.newDrawable("workerdrawable", offlineColor);
			style.over = skin.newDrawable("workerdrawable", offlineColor);

			TextButton workerImage = new TextButton("", style);
			workerImage.setName("" + i);
			float width = workerTable.getWidth()/15 - padding;
			workerTable.add(workerImage).width(width).height(workerTable.getHeight()).spaceLeft(padding).align(Align.left);
			workerImage.addListener(new ClickListener() {
	        	@Override
				public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
	        		selectedIndex = Integer.parseInt(event.getListenerActor().getName());
	        		if(selectedIndex >= starSystem.getWorker(WorkerType.FREE_WORKER) + starSystem.getWorker(workerType)) {
	        			selectedIndex = starSystem.getWorker(WorkerType.FREE_WORKER) + starSystem.getWorker(workerType) - 1;
	        		}
	        		starSystem.setWorker(workerType, SetWorkerMode.SET_WORKER_MODE_SET, selectedIndex + 1);
	        		race.reflectPossibleResearchOrSecurityWorkerChange(starSystem.getCoordinates(), true, false);
	        		selectUntilIndex();
	        		return true;
	        	};
			});
		}
		selectUntilIndex();
	}
	private void selectUntilIndex() {
		for(int k = 0; k < workerTable.getCells().size; k++) {
			TextButton b = (TextButton)workerTable.getCells().get(k).getActor();
			System.out.println(workerType.getGraphic() + k + " " + selectedIndex);
			Color color;
			if(k <= selectedIndex) {
				int c = k * 4;
				if(c > 230)
					c = 200;
				color = new Color((230-c)/255.0f, (230-c/2)/255.0f, 20/255.0f, 1.0f);
			} else {
				color = new Color(42/255.0f,46/255.0f,30/255.0f, 1.0f);
			}
			TextButtonStyle style = b.getStyle();
			style.up = skin.newDrawable("workerdrawable", color);
			style.down = skin.newDrawable("workerdrawable", color);
			style.over = skin.newDrawable("workerdrawable", color);
		}
	}
	public void decrementIndex() {
		//TODO:
	}
	public void incrementIndex() {
		//TODO:
	}
	public int selectedIndex() {
		return selectedIndex;
	}
}
