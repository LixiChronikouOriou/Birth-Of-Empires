package com.blotunga.bote.achievements;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;

public class Achievement implements Json.Serializable {
    private AchievementsList type;
    private String name;
    private String description;

    public Achievement() {
        this(AchievementsList.achievementAllHaveBeenEliminated, "", "");
    }

    public Achievement(AchievementsList type) {
        this(type, "", "");
    }

    public Achievement(AchievementsList type, String name, String description) {
        this.type = type;
        this.name = name;
        this.description = description;
    }

    @Override
    public void write(Json json) {
        json.writeObjectStart(type.name());
        json.writeValue(name, description);
        json.writeObjectEnd();
    }

    @Override
    public void read(Json json, JsonValue jsonData) {
        type = AchievementsList.fromEnumName(jsonData.child().name());
        name = jsonData.child().child().name();
        description = jsonData.child().child().asString();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public AchievementsList getType() {
        return type;
    }
}
