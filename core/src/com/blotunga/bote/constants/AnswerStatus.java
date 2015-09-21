package com.blotunga.bote.constants;

public enum AnswerStatus {
    DECLINED(0),
    ACCEPTED(1),
    NOT_REACTED(2);

    private int type;

    private AnswerStatus(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }
}
