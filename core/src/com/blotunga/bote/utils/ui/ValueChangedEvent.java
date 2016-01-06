package com.blotunga.bote.utils.ui;

public interface ValueChangedEvent {
    /**
     * @param typeID - the type of the value (internal to the handler)
     * @param value - the value itself
     */
    public void valueChanged(int typeID, int value);
}
