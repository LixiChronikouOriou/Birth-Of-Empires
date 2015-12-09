package com.blotunga.bote.utils.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Table;

public class LongPressTableTooltip extends LongPressTooltip<Table> {

    public LongPressTableTooltip(Table contents) {
        super(contents);
    }

    public Table getTable() {
        return container.getActor();
    }
}
