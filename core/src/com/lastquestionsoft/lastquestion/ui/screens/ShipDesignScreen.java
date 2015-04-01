package com.lastquestionsoft.lastquestion.ui.screens;

import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.ui.shipdesignview.ShipDesignBottomView;
import com.lastquestionsoft.lastquestion.ui.shipdesignview.ShipDesignView;

public class ShipDesignScreen extends ZoomableScreen {
	private ShipDesignBottomView shipDesignBottomView;
	private ShipDesignView shipDesignView;

	public ShipDesignScreen(final ScreenManager screenManager) {
		super(screenManager, "designmenu", "researchV3");
		float xOffset = sidebarLeft.getPosition().getWidth();
		float yOffset = backgroundBottom.getHeight();

		shipDesignBottomView = new ShipDesignBottomView(screenManager, mainStage, skin, xOffset);
		shipDesignView = new ShipDesignView(screenManager, mainStage, skin, xOffset, yOffset);
	}
	@Override
	public void show() {
		super.show();
		shipDesignBottomView.show(shipDesignView.show());
	}
	@Override
	public void hide() {
		shipDesignView.hide();
		shipDesignBottomView.hide();
	}
	@SuppressWarnings("unused")
	public void setSubMenu(int id) {
	}
}
