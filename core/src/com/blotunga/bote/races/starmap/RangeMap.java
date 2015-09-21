package com.blotunga.bote.races.starmap;

public class RangeMap {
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
}