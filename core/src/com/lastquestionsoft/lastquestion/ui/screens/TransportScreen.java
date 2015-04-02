package com.lastquestionsoft.lastquestion.ui.screens;

import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.ui.transportview.TransportView;

public class TransportScreen extends ZoomableScreen {
	private TransportView transportView;

	public TransportScreen(final ScreenManager screenManager) {
		super(screenManager, "transportmenu", "");
		float xOffset = sidebarLeft.getPosition().getWidth();

		transportView = new TransportView(screenManager, mainStage, skin, xOffset);
	}
	@Override
	public void show() {
		super.show();
		transportView.show();
	}
	@Override
	public void hide() {
		transportView.hide();
	}
	@SuppressWarnings("unused")
	public void setSubMenu(int id) {
	}
}
