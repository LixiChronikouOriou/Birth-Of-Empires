package com.blotunga.bote.starsystem;

import java.util.Iterator;

import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;

public class GlobalBuildings {
    private ObjectMap<String, IntArray> globalBuildings;

    public GlobalBuildings() {
        globalBuildings = new ObjectMap<String, IntArray>();
    }

    public int getCountGlobalBuilding(String raceID, int id) {
        int cnt = 0;
        for (Iterator<Entry<String, IntArray>> iter = globalBuildings.entries().iterator(); iter.hasNext();) {
            Entry<String, IntArray> e = iter.next();
            for (int i = 0; i < e.value.size; i++)
                if (e.value.get(i) == id)
                    cnt++;
        }
        return cnt;
    }

    public void addGlobalBuilding(String raceID, int id) {
        IntArray ar = null;
        for (Iterator<Entry<String, IntArray>> iter = globalBuildings.entries().iterator(); iter.hasNext();) {
            Entry<String, IntArray> e = iter.next();
            if (e.key.equals(raceID))
                ar = e.value;
        }
        if (ar == null)
            ar = new IntArray(1);
        ar.add(id);
        globalBuildings.put(raceID, ar);
    }

    public void deleteGlobalBuilding(String raceID, int id) {
        for (Iterator<Entry<String, IntArray>> iter = globalBuildings.entries().iterator(); iter.hasNext();) {
            Entry<String, IntArray> e = iter.next();
            for (int i = 0; i < e.value.size; i++)
                if (e.value.get(i) == id) {
                    e.value.removeIndex(i);
                    return;
                }
        }
    }

    public void reset() {
        globalBuildings.clear();
    }
}
