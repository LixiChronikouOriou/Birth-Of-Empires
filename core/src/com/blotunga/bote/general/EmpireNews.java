package com.blotunga.bote.general;

import com.blotunga.bote.utils.IntPoint;

public class EmpireNews {
    public enum EmpireNewsType {
        NO_TYPE,
        ECONOMY,
        RESEARCH,
        SECURITY,
        DIPLOMACY,
        MILITARY,
        SOMETHING
    };

    private String text;
    private EmpireNewsType type;
    private IntPoint coord; //coordinates of the system which is affected by the news
    private int flag; //extra info which can be passed

    public EmpireNews() {
        text = "";
        type = EmpireNewsType.NO_TYPE;
        coord = new IntPoint();
        flag = 0;
    }

    public void CreateNews(String message, EmpireNewsType messageType, int flag) {
        CreateNews(message, messageType, "", new IntPoint(), false, flag);
    }

    public void CreateNews(String message, EmpireNewsType messageType) {
        CreateNews(message, messageType, "", new IntPoint());
    }

    public void CreateNews(String message, EmpireNewsType messageType, String systemName, IntPoint coordinates,
            boolean update) {
        CreateNews(message, messageType, systemName, coordinates, update, 0);
    }

    public void CreateNews(String message, EmpireNewsType messageType, String systemName, IntPoint coordinates) {
        CreateNews(message, messageType, systemName, coordinates, false, 0);
    }

    public void CreateNews(String message, EmpireNewsType messageType, String systemName, IntPoint coordinates,
            boolean update, int flag) {
        type = messageType;
        coord = coordinates;
        this.flag = flag;

        switch (type) {
            case ECONOMY: {
                if (!systemName.isEmpty()) {
                    if (!update)
                        text = StringDB.getString("BUILDING_FINISH", false, message, systemName);
                    else
                        text = StringDB.getString("UPGRADE_FINISH", false, message, systemName);
                } else
                    text = String.format(message);
                break;
            }
            default:
                text = String.format(message);
                break;
        }
    }

    public EmpireNewsType getType() {
        return type;
    }

    public IntPoint getCoord() {
        return coord;
    }

    public int getFlag() {
        return flag;
    }

    public String getText() {
        return text;
    }
}
