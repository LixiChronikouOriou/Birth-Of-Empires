package com.lastquestionsoft.lastquestion.ui.screens;

import com.badlogic.gdx.Gdx;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.ui.universemap.RightSideBar;
import com.lastquestionsoft.lastquestion.utils.IntPoint;


public class FleetScreen extends ZoomableScreen {
	private RightSideBar sidebarRight;

	public FleetScreen(ScreenManager screenManager) {
		super(screenManager, "fleetmenu", "");
		sidebarRight = new RightSideBar(screenManager, this);
		sidebarRight.getStage().getViewport().setCamera(sidebarLeft.getStage().getCamera());
		inputs.addProcessor(sidebarRight.getStage());
		setBackgroundSize((int)(Gdx.graphics.getWidth() - sidebarLeft.getPosition().getWidth() - sidebarRight.getPosition().getWidth()), Gdx.graphics.getHeight());
	}
	@Override
	public void show() {
		sidebarLeft.showInfo(0);
		IntPoint coord = game.getUniverseMap().getRenderer().getRightSideBar().getStarSystemCoord();
		sidebarRight.setStarSystemInfo(game.getUniverseMap().getStarSystemAt(coord));
		sidebarRight.getShipRenderer().selectShip(game.getUniverseMap().getCurrentShip());
		sidebarRight.refreshShips();
	}
	@Override
	public void render(float delta) {
		super.render(delta);
		sidebarRight.getStage().act(1/30.0f);
		sidebarRight.getStage().draw();
	}
	@Override
	public void hide() {
		game.getUniverseMap().getRenderer().showPlanets();
	}
}
