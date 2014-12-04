package com.lastquestionsoft.lastquestion.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.input.GestureDetector.GestureAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

public class GestureCameraController extends GestureAdapter {
	final OrthographicCamera camera;
	final Vector3 curr = new Vector3();
	final Vector3 last = new Vector3(-1, -1, -1);
	final Vector3 delta = new Vector3();
	float origDistance;
	float origZoom;
	float minZoom;
	float maxZoom;

	public GestureCameraController (OrthographicCamera camera) {
		this(camera, 1, (float)Gdx.graphics.getWidth()/144);
	}
	public GestureCameraController (OrthographicCamera camera, float minZoom, float maxZoom) {
		this.camera = camera;
		this.minZoom = minZoom;
		this.maxZoom = maxZoom;
	}
	@Override
	public boolean zoom (float initialDistance, float distance) {
		if(initialDistance != origDistance){
			origDistance = initialDistance;
			origZoom = camera.zoom;
		}
		float amount = initialDistance/distance;
		camera.zoom = origZoom*amount;
		if(amount > 1 && camera.zoom > maxZoom)
			camera.zoom = maxZoom;
		else if (amount < 1 && camera.zoom < minZoom)
			camera.zoom = minZoom;

		return true;
	}
	@Override
	public boolean pinch (Vector2 initialPointer1, Vector2 initialPointer2, Vector2 pointer1, Vector2 pointer2) {
		return false;
	}
}
