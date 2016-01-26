package com.blotunga.bote.utils;

public class IntPoint implements Comparable<IntPoint> {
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
        if (this == obj)
            return true;
        if (obj == null || obj.getClass() != this.getClass())
            return false;
        IntPoint p = (IntPoint) obj;
        return this.x == p.x && this.y == p.y;
    }

    public boolean inRect(int x1, int y1, int x2, int y2) {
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

    @Override
    public int hashCode() {
        return y + 1000 * x;
    }

    @Override
    public int compareTo(IntPoint o) {//it's a bit arbitrary but we consider x as the main driver of the comparison
        int coord = y + 1000 * x;
        int coordo = o.y + 1000 * o.x;

        if (coord < coordo)
            return -1;
        else if (coord > coordo)
            return 1;
        else
            return 0;
    }
}