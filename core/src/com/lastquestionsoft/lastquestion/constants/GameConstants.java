package com.lastquestionsoft.lastquestion.constants;

import com.badlogic.gdx.math.Vector2;

public class GameConstants {
	public final static int MAX_FOOD_STORE			=	25000;
	public final static int MAX_RES_STORE			=	125000;
	public final static int MAX_DERITIUM_STORE		=	100;

	public static int setAttributes(boolean is, int attribute, int variable) {
		if(is)
			variable |= attribute;
		else
			variable &= ~attribute;
		return variable;
	}

	public static boolean PT_IN_RECT(Vector2 pt, float x1, float y1, float x2, float y2) {
		return (x1 <= pt.x && pt.x < x2) && (y1 <= pt.y && pt.y < y2);
	}
}
