package com.lastquestionsoft.lastquestion.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ships.ShipMap;
import com.lastquestionsoft.lastquestion.ui.universemap.RightSideBar;
import com.lastquestionsoft.lastquestion.ui.universemap.ShipRenderer;
import com.lastquestionsoft.lastquestion.utils.IntPoint;


public class FleetScreen extends ZoomableScreen {
	private RightSideBar sidebarRight;
	private Table nameTable;
	private Table toFleetTable;
	private Table fromFleetTable;
	private ShipRenderer shipRenderer;
    final private float shipPadding = Gdx.graphics.getHeight()/36;

	public FleetScreen(ScreenManager screenManager) {
		super(screenManager, "fleetmenu", "");
		float xOffset = sidebarLeft.getPosition().getWidth();
		Major playerRace = game.getRaceController().getPlayerRace();

		sidebarRight = new RightSideBar(screenManager, this);
		sidebarRight.getStage().getViewport().setCamera(sidebarLeft.getStage().getCamera());
		inputs.addProcessor(sidebarRight.getStage());
		setBackgroundSize((int)(Gdx.graphics.getWidth() - xOffset - sidebarRight.getPosition().getWidth()), Gdx.graphics.getHeight());

		Color normalColor = playerRace.getRaceDesign().clrNormalText;

		nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(0, 800, 945, 40);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        mainStage.addActor(nameTable);
        nameTable.add(StringDB.getString("FLEET_MENUE"), "hugeFont", normalColor);
        nameTable.setVisible(true);

        rect = GameConstants.coordsToRelative(335, 760, 290, 675);
        rect.x += xOffset;
		float shipWidth = rect.width / 2 - shipPadding*2;
		float shipHeight = shipWidth * 0.75f;
		int shipsInPage = (int)(rect.height/shipHeight);
		shipHeight = Math.round(shipHeight / 20) * 20.0f;
		shipWidth = shipHeight / 0.75f;
		float tableHeight = shipHeight * shipsInPage;
		Rectangle shipRendererPosition = new Rectangle(rect.x + shipPadding, rect.y, rect.width - shipPadding*2, tableHeight);
        shipRenderer = new ShipRenderer(screenManager, shipRendererPosition, shipsInPage, shipWidth, shipHeight, shipPadding);
	}
	@Override
	public void show() {
		sidebarLeft.showInfo(0);
		IntPoint coord = game.getUniverseMap().getRenderer().getRightSideBar().getStarSystemCoord();
		sidebarRight.setStarSystemInfo(game.getUniverseMap().getStarSystemAt(coord));
		sidebarRight.getShipRenderer().selectShip(game.getUniverseMap().getCurrentShip());
		sidebarRight.refreshShips();
		ShipMap map = game.getUniverseMap().getShipMap();
		shipRenderer.hideShips();
		shipRenderer.drawShips(null, map.getAt(map.fleetShip()), mainStage, skin);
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
