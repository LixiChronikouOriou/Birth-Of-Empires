package com.lastquestionsoft.lastquestion.ui.systemview;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.WorkerType;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;

public class SystemProduction {
	private StarSystem starSystem;
	private Skin skin;
    final private ScreenManager manager;
    private Stage stage;
    private float xOffset;
    private WorkerDisplay[] workersDisplay;

	public SystemProduction(final ScreenManager manager,Stage stage, Skin skin, Rectangle position) {
        this.manager = manager;
		this.skin = skin;
		this.stage = stage;
		xOffset = position.getWidth();

		TextureRegion dr = new TextureRegion((Texture)manager.getAssetManager().get("ui/workerselect.png"));
		skin.add("workerdrawable", dr);

		//Rectangle rect = GameConstants.coordsToRelative(245, 585, 430, 40);
		workersDisplay = new WorkerDisplay[WorkerType.RESEARCH_WORKER.getType() + 1];
		for(int i = WorkerType.FOOD_WORKER.getType(); i <= WorkerType.RESEARCH_WORKER.getType(); i++) {
			Rectangle rect = GameConstants.coordsToRelative(245, 685 - i * 100, 430, 40);
			rect.x += xOffset;
			workersDisplay[i] = new WorkerDisplay(rect, skin, manager.getRaceController().getPlayerRace());
			stage.addActor(workersDisplay[i]);
		}

		hide();
	}
	public void show() {
		for(int i = WorkerType.FOOD_WORKER.getType(); i <= WorkerType.RESEARCH_WORKER.getType(); i++) {
			WorkerType wk = WorkerType.fromWorkerType(i);
			workersDisplay[i].update(starSystem, wk);
			workersDisplay[i].setVisible(true);
		}
	}
	public void hide() {
		for(int i = WorkerType.FOOD_WORKER.getType(); i <= WorkerType.RESEARCH_WORKER.getType(); i++) {
			workersDisplay[i].setVisible(false);
		}
	}
	public void setStarSystem(StarSystem system) {
		this.starSystem = system;
	}
}
