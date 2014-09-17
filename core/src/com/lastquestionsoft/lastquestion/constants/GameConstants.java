package com.lastquestionsoft.lastquestion.constants;


public class GameConstants {
	public final static int MAX_FOOD_STORE			=	25000;
	public final static int MAX_RES_STORE			=	125000;
	public final static int MAX_DERITIUM_STORE		=	100;
	public final static int MAX_MORALE				=	200;
	public final static double DAMAGE_TO_HULL 		=   0.1; // percent of damage which always hits the hull
	public final static double SPECIAL_RESEARCH_DIV =   1.67;// value by which the researchpoints for the special research are divided (higher means less RP needed)
	public final static double TECH_PROD_BONUS		=	2.0; //techbonus on production (for example 2%/level for energy etc)
	public final static int ALE						=	8;	// assembly list entries
	public final static int NOBIOL					=	12; // Number of Buildings in Overview List

	public final static int TRADEROUTEHAB			= 	20; // number of inhabitants needed for a traderoute
	public final static int NO_TRADEROUTES_IN_LIST 	= 	5;
	public final static double POPSUPPORT_MULTI		=	3.0; //multiplier for ship support costs

	public static int setAttributes(boolean is, int attribute, int variable) {
		if(is)
			variable |= attribute;
		else
			variable &= ~attribute;
		return variable;
	}
}
