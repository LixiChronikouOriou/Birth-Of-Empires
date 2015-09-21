package com.blotunga.bote.ui.screens;

import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.ui.shipdesignview.ShipDesignBottomView;
import com.blotunga.bote.ui.shipdesignview.ShipDesignView;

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
        super.hide();
        shipDesignView.hide();
        shipDesignBottomView.hide();
    }

    @SuppressWarnings("unused")
    public void setSubMenu(int id) {
    }
}
