package com.lastquestionsoft.lastquestion.utils;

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
	
	public GestureCameraController (OrthographicCamera camera) {
		this.camera = camera;
	}

	@Override
	public boolean zoom (float initialDistance, float distance) {
		System.out.println("Zoom");
		if(initialDistance != origDistance){
			origDistance = initialDistance;
			origZoom = camera.zoom;
		}
		camera.zoom = origZoom*distance/initialDistance;		
		return false;
	}

	@Override
	public boolean pinch (Vector2 initialPointer1, Vector2 initialPointer2, Vector2 pointer1, Vector2 pointer2) {
		return false;
	}

}
