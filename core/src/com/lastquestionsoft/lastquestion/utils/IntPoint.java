package com.lastquestionsoft.lastquestion.utils;

public class IntPoint {
	public int x;
	public int y;
    public IntPoint() {
        this(-1, -1);
    }
	public IntPoint(int x, int y) {
		this.x = x;
		this.y = y;
	}
	public IntPoint(IntPoint p) {
		this.x = p.x;
		this.y = p.y;
	}
	@Override
	public boolean equals(Object obj) {
		if(obj instanceof IntPoint) {
			IntPoint p = (IntPoint)obj;
			return p.x == x && p.y == y;
		} else
			return false;
	}
	public boolean inRect(int x1, int y1, int x2, int y2)
	{
		return (x1 <= x && x < x2) && (y1 <= y && y < y2);
	}
	public void add(IntPoint p) {
		x += p.x;
		y += p.y;
	}
	@Override
	public String toString() {
		return x + ", " + y;
	}
}