package com.blotunga.bote.achievements;

public enum AchievementsList {
    achievementHumansAboveAll("CgkIge37yogUEAIQAg","major1"),
    achievementWeHaveProfit("CgkIge37yogUEAIQAw", "major2"),
    achievementTrueWarriors("CgkIge37yogUEAIQBA", "major3"),
    achievementWeWatchEverything("CgkIge37yogUEAIQBQ", "major4"),
    achievementKneelBeforeUs("CgkIge37yogUEAIQBg", "major5"),
    achievementAllHaveBeenEliminated("CgkIge37yogUEAIQBw", "major6"),
    achievementYouHaveToStartSomewhere("CgkIge37yogUEAIQCA", "easy"),
    achievementICanDoThis("CgkIge37yogUEAIQCQ", "normal"),
    achievementItsGettingHarder("CgkIge37yogUEAIQCg", "hard"),
    achievementDoesThisGetAnyHarder("CgkIge37yogUEAIQCw", "veryhard"),
    achievementGodlike("CgkIge37yogUEAIQDA", "godlike"),
    achievementVanquisher("CgkIge37yogUEAIQDQ", "vanquisher"),
    achievementConqueror("CgkIge37yogUEAIQDg", "conqueror"),
    achievementGrandAdmiral("CgkIge37yogUEAIQDw", "grand-admiral"),
    achievementPeacemaker("CgkIge37yogUEAIQEA", "peacemaker"),
    achievementTechnomage("CgkIge37yogUEAIQEQ", "technomage"),
    achievementShadow("CgkIge37yogUEAIQEg", "shadow"),
    achievementTerraNova("CgkIge37yogUEAIQEw", "terranova"),
    achievementColonizer("CgkIge37yogUEAIQFA", "colonizer"),
    achievementGenesis("CgkIge37yogUEAIQFQ", "genesis"),
    achievementToBoldlyGo("CgkIge37yogUEAIQFg", "toboldlygo"),
    achievementExplorer("CgkIge37yogUEAIQFw", "explorer"),
    achievementFoothold("CgkIge37yogUEAIQGA", "foothold"),
    achievementShipwright("CgkIge37yogUEAIQGQ", "shipwright"),
    achievementWhenDiplomacyFails("CgkIge37yogUEAIQJQ", "whendiplofails"),
    achievementGunsBlazing("CgkIge37yogUEAIQJg", "gunsblazing"),
    achievementFirstContact("CgkIge37yogUEAIQJw", "firstcontact"),
    achievementRockefeller("CgkIge37yogUEAIQKg", "rockefeller"),
    achievementCroesus("CgkIge37yogUEAIQKQ", "croesus"),
    achievementLostInSpace("CgkIge37yogUEAIQKA", "lostinspace"),
    achievementPasteur("CgkIge37yogUEAIQGg", "pasteur"),
    achievementTesla("CgkIge37yogUEAIQGw", "tesla"),
    achievementVonNeumann("CgkIge37yogUEAIQHA", "vonneumann"),
    achievementBessemer("CgkIge37yogUEAIQHQ", "bessemer"),
    achievementVonBraun("CgkIge37yogUEAIQHg", "vonbraun"),
    achievementOppenheimer("CgkIge37yogUEAIQHw", "oppenheimer"),
    achievementGalacticBarony("CgkIge37yogUEAIQIA", "barony"),
    achievementGalacticDuchy("CgkIge37yogUEAIQIQ", "duchy"),
    achievementGalacticKingdom("CgkIge37yogUEAIQIg", "kingdom"),
    achievementGalacticRepublic("CgkIge37yogUEAIQIw", "republic"),
    achievementGalacticEmpire("CgkIge37yogUEAIQJA", "empire");

    private String id;
    private String imgName;

    private AchievementsList(String id, String imgName) {
        this.id = id;
        this.imgName = imgName;
    }

    public String getId() {
        return id;
    }

    public String getImgPath() {
        return "graphics/achievements/" + imgName + ".png";
    }
}
