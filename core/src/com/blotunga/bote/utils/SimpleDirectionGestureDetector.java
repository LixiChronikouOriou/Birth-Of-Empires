package com.blotunga.bote.utils;

import com.badlogic.gdx.input.GestureDetector;

public class SimpleDirectionGestureDetector extends GestureDetector {
    public interface DirectionListener {
        void onLeft();

        void onRight();

        void onUp();

        void onDown();
    }

    public SimpleDirectionGestureDetector(DirectionListener directionListener) {
        super(new DirectionGestureListener(directionListener));
        setMaxFlingDelay((long) (0.3f * 1000000000l));
    }

    private static class DirectionGestureListener extends GestureAdapter {
        DirectionListener directionListener;
        float velocityThreshold = 100.0f;

        public DirectionGestureListener(DirectionListener directionListener) {
            this.directionListener = directionListener;
        }

        @Override
        public boolean fling(float velocityX, float velocityY, int button) {
            if (Math.abs(velocityX) > Math.abs(velocityY)) {
                if (velocityX > velocityThreshold) {
                    directionListener.onRight();
                } else if(velocityX < -velocityThreshold) {
                    directionListener.onLeft();
                }
            } else {
                if (velocityY > velocityThreshold) {
                    directionListener.onDown();
                } else if(velocityY < -velocityThreshold) {
                    directionListener.onUp();
                }
            }
            return super.fling(velocityX, velocityY, button);
        }

    }

}
