package com.blotunga.bote.general;

import com.blotunga.bote.constants.SndMgrValue;

class SndMgrMessageEntry implements Comparable<SndMgrMessageEntry> {
    public SndMgrValue message;
    public String race;
    public int priority;
    public float volume;

    public SndMgrMessageEntry(SndMgrValue message, String race, int priority, float volume) {
        this.message = message;
        this.race = race;
        this.priority = priority;
        this.volume = volume;
    }

    @Override
    public int compareTo(SndMgrMessageEntry o) {
        return (priority < o.priority) ? -1 : ((priority == o.priority) ? 0 : 1);
    }
}