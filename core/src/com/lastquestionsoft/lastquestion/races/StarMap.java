package com.lastquestionsoft.lastquestion.races;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;

import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.galaxy.StarSystem;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class StarMap {
	private enum RangeTypes {
		SM_RANGE_SPACE(0),
		SM_RANGE_FAR(1),
		SM_RANGE_MIDDLE(2),
		SM_RANGE_NEAR(3);

		int type;
		private RangeTypes(int type) {
			this.type = type;
		}
		public int getType() {
			return type;
		}
	}

	private class RangeMap {
		int[] range;			///< keeps the range matrix
		int w;					///< number of columns in the range matrix
		int h;					///< number of lines in the range matrix
		int x0;					///< zero based index of a column; the matrix will be set up so that the column is over the sector of an outpost
		int y0;					///< zero based index of a line; the matrix will be set up so that the line is over the sector of an outpost

		public RangeMap() {
			w = 0;
			h = 0;
			x0 = 0;
			y0 = 0;
			range = null;
		}
	};

	private class PathSector implements Comparator<PathSector>{
		boolean used;		///< true if the node was already used, false otherwise
		double distance;	///< distance to start
		int hops;			///< number of hops from start sector
		IntPoint parent;	///< coordinates of the parent
		IntPoint position;	///< coordinates of the sector

		public PathSector() {
			used = false;
			distance = 0;
			hops = 0;
			parent = new IntPoint(-1, -1);
			position = new IntPoint(-1, -1);
		}

		@Override
		public int compare(PathSector arg0, PathSector arg1) {
			if(arg0.distance < arg1.distance)
				return -1;
			else if(arg0.distance == arg1.distance)
				return 0;
			else
				return 1;
		}
	}

	private int[] range;			///< map which contains the distance to the next outpost (x, y) - models influence of the outpost
	private IntPoint selection;		///< coordinates of the selected sector (-1,-1) if none is selected
	private Array<IntPoint> bases;	///< list of sectors which contain an outpost
	private RangeMap rangeMap;		///< the local rangeMap which is used for newly added outposts

	private static double[] badMapModifiers;	///< some sectors are dangerous so should not be crossed except by purpose

	private Array<PathSector> pathMap;		///< array which contains informations for calculating the shortest routes
	private ArrayList<PathSector> leaves;	///< list of neighbors which can be reached from the current leaf
	private IntPoint pathStart;				///< start sector by last call of calcPath(), (-1,-1) if not set
	private int pathRange;					///< range by last call of calcPath(), 0 if not set
	boolean isAICalculation;				///< activates extra calculations for outpost build
	int aiRange;							///< maximum range inside which an outpost should be built and which should be contiguous
	private Array<IntPoint> aiTargets;		///< target which are preferred when expanding
	private Array<IntPoint> aiKnownSystems; ///< list of systems known to AI (by scanning)
	private int[] aiRangePoints;			///< territory growth for sector (x,y) if an outpost was built in that sector
	private int[] aiNeighbourCount;			///< for sectors outside the selected range the number of neighbors inside range
	private int[] aiConnectionPoints;		///< for the connection of a territory so that there are no holes and to avoid territories which aren't connected
	private int[] aiTargetPoints;			///< values for preferred growth directions
	private int[] aiBadPoints;				///< negative scoring for a territory because of enemy borders. The ai should build an outpost in an empy space in the middle of enemy territory

	public StarMap() {
		this(false, RangeTypes.SM_RANGE_NEAR.getType());
	}
	public StarMap(boolean aiCalculation, int aiRange){
		isAICalculation = true; // so that stuff is calculated even for the player, but not applied
		int size = GamePreferences.gridSizeX * GamePreferences.gridSizeY;
		range = new int[size];
		Arrays.fill(range, RangeTypes.SM_RANGE_SPACE.getType());
		selection = new IntPoint(-1, -1);
		bases = new Array<IntPoint>();

		rangeMap = new RangeMap();
		rangeMap.w = rangeMap.h = 7;
		rangeMap.x0 = rangeMap.y0 = 3;
		int rm[] =	{0, 0, 1, 1, 1, 0, 0,
					 0, 1, 2, 2, 2, 1, 0,
					 1, 2, 3, 3, 3, 2, 1,
					 1, 2, 3, 3, 3, 2, 1,
					 1, 2, 3, 3, 3, 2, 1,
					 0, 1, 2, 2, 2, 1, 0,
					 0, 0, 1, 1, 1, 0, 0};
		rangeMap.range = rm;

		pathMap = new Array<PathSector>();
		leaves = new ArrayList<PathSector>();
		pathStart = new IntPoint(-1, -1);
		pathRange = 0;
		aiTargets = new Array<IntPoint>();
		aiKnownSystems = new Array<IntPoint>();
		aiRangePoints = new int[size];
		Arrays.fill(aiRangePoints, 0);
		aiNeighbourCount = new int[size];
		Arrays.fill(aiNeighbourCount, 0);
		aiConnectionPoints = new int[size];
		Arrays.fill(aiConnectionPoints, 0);
		aiTargetPoints = new int[size];
		Arrays.fill(aiTargetPoints, 0);
		aiBadPoints = new int[size];
		Arrays.fill(aiBadPoints, 0);
	}
	public static void AllocateStatics() {
		badMapModifiers = new double[GamePreferences.gridSizeX * GamePreferences.gridSizeY];
		Arrays.fill(badMapModifiers, 0.0);
	}
	public static int coordsToIndex(int x, int y){
		return x + GamePreferences.gridSizeX*y;
	}
	public static int coordsToIndex(IntPoint p) {
		return coordsToIndex(p.x, p.y);
	}
	public int getRange(IntPoint p) {
		return (3 - range[coordsToIndex(p)]);
	}
	public void setRangeMap(int rangeMap[], int w, int h, int x0, int y0) {
		this.rangeMap.range = rangeMap;
		this.rangeMap.w = w;
		this.rangeMap.h = h;
		this.rangeMap.x0 = x0;
		this.rangeMap.y0 = y0;
	}
	private int getRangeMapValue(int x, int y) {
		x += rangeMap.x0;
		y += rangeMap.y0;
		return rangeMap.range[y * rangeMap.w + x];
	}
	public void select(IntPoint sector) {
		if(sector.x > -1 && sector.y > -1)
			selection = sector;
	}
	public void deSelect()
	{
		selection.x = selection.y = -1;
	}
	/**
	 * returns if a base exists at the specified coordinates
	 * @param sector
	 * @return
	 */
	public boolean hasBase(IntPoint sector) {
		for(IntPoint p : bases)
			if(sector.equals(p))
				return true;
		return false;
	}
	public void addBase(IntPoint sector, int propTech) {
		if(!hasBase(sector))
			bases.add(sector);

		//TODO : calcrangemap
	}
	public void setFullRangeMap(){
		setFullRangeMap(RangeTypes.SM_RANGE_NEAR.getType(), new Array<IntPoint>());
	}
	public void setFullRangeMap(int nRange, Array<IntPoint> exceptions) {
		for(int y = 0; y < GamePreferences.gridSizeY; y++)
			for(int x = 0; x < GamePreferences.gridSizeY; x++)
				if((exceptions.size == 0) || (exceptions.contains(new IntPoint(x, y), false) == false))
					range[coordsToIndex(x, y)] = nRange;
	}
	public void synchronizeWithMap(Array<StarSystem> systems,  HashSet<String> races ) {
		for(StarSystem s : systems) {
			IntPoint co = s.getCoordinates();
			if((range[coordsToIndex(co)] > 0) && (races.contains(s.getOwnerId())))
				range[coordsToIndex(co)] = 0;
		}
	}
}
