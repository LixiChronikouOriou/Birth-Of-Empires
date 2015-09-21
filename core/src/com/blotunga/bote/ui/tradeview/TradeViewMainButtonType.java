package com.blotunga.bote.ui.tradeview;

import com.badlogic.gdx.utils.IntMap;

public enum TradeViewMainButtonType {
    EXCHANGE_BUTTON("BTN_STOCK_EXCHANGE", "trademenu", 0),
    MONOPOLY_BUTTON("BTN_MONOPOLY", "monopolmenu", 1),
    TRANSFERS_BUTTON("BTN_TRANSFERS", "tradetransfermenu", 2);

    private String label;
    private String bgImage;
    private int ord;
    private static final IntMap<TradeViewMainButtonType> intToTypeMap = new IntMap<TradeViewMainButtonType>();

    TradeViewMainButtonType(String label, String bgImage, int ord) {
        this.label = label;
        this.bgImage = bgImage;
        this.ord = ord;
    }

    static {
        for (TradeViewMainButtonType tt : TradeViewMainButtonType.values()) {
            intToTypeMap.put(tt.ord, tt);
        }
    }

    public String getLabel() {
        return label;
    }

    public String getBgImage() {
        return bgImage;
    }

    public static TradeViewMainButtonType fromInt(int i) {
        TradeViewMainButtonType tt = intToTypeMap.get(i);
        return tt;
    }
}
