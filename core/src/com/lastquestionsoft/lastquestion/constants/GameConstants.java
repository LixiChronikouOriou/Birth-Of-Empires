package com.lastquestionsoft.lastquestion.constants;


public class GameConstants {
	public final static int MAX_FOOD_STORE			=	25000;
	public final static int MAX_RES_STORE			=	125000;
	public final static int MAX_DERITIUM_STORE		=	100;
	public final static double DAMAGE_TO_HULL 		=   0.1; // percent of damage which always hits the hull

	public static int setAttributes(boolean is, int attribute, int variable) {
		if(is)
			variable |= attribute;
		else
			variable &= ~attribute;
		return variable;
	}
}
