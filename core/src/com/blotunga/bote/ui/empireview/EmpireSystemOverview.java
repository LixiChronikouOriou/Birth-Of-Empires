package com.blotunga.bote.ui.empireview;

import java.util.Arrays;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ResourceTypes;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.starsystem.Building;
import com.blotunga.bote.starsystem.BuildingInfo;
import com.blotunga.bote.starsystem.StarSystem;
import com.blotunga.bote.utils.IntPoint;
import com.blotunga.bote.utils.Pair;

public class EmpireSystemOverview {
    final private ScreenManager manager;
    private Stage stage;
    private Skin skin;
    private float xOffset;
    private Major playerRace;
    private TextButton[] buttons;
    private EmpireSystemOverviewFilterType selectedButton;
    private int numButtons = EmpireSystemOverviewFilterType.values().length;
    private Table nameTable;
    private Color normalColor;
    private Color markColor;
    private Color oldColor;
    private Texture selectTexture;
    private VerticalGroup systemScrollTable;
    private ScrollPane systemScroller;
    private Table headerTable;
    private Button systemSelection = null;
    private Array<Button> systemItems;
    private StarSystem clickedSystem;

    private enum GlobalHeader {
        SECTOR("SECTOR", 60),
        NAME("NAME", 145);

        private String caption;
        private float width;

        private GlobalHeader(String caption, float width) {
            this.caption = caption;
            this.width = width;
        }

        public String getCaption() {
            return StringDB.getString(caption);
        }

        public float getWidth() {
            return GameConstants.wToRelative(width);
        }
    }

    private enum NormalHeader {
        MORAL("MORAL", 130),
        FOOD("FOOD", 80),
        STORAGE("STORAGE", 100),
        INDUSTRY("INDUSTRY", 95),
        CREDITS("CREDITS", 100),
        JOB("JOB", 365);

        private String caption;
        private float width;

        private NormalHeader(String caption, float width) {
            this.caption = caption;
            this.width = width;
        }

        public String getCaption() {
            return StringDB.getString(caption);
        }

        public float getWidth() {
            return GameConstants.wToRelative(width);
        }
    }

    enum ResourceHeader {
        TITAN("TITAN", 140),
        DEUTERIUM("DEUTERIUM", 140),
        DURANIUM("DURANIUM", 140),
        CRYSTAL("CRYSTAL", 140),
        IRIDIUM("IRIDIUM", 140),
        DERITIUM("DERITIUM", 170);
        private String caption;
        private float width;

        private ResourceHeader(String caption, float width) {
            this.caption = caption;
            this.width = width;
        }

        public String getCaption() {
            return StringDB.getString(caption);
        }

        public float getWidth() {
            return GameConstants.wToRelative(width);
        }
    }

    enum DefenceHeader {
        TROOPS("TROOPS", 150),
        SHIELDPOWER("SHIELDPOWER", 180),
        SHIPDEFEND("SHIPDEFEND", 180),
        GROUNDDEFEND("GROUNDDEFEND", 180),
        SCANPOWER("SCANPOWER", 180);

        private String caption;
        private float width;

        private DefenceHeader(String caption, float width) {
            this.caption = caption;
            this.width = width;
        }

        public String getCaption() {
            return StringDB.getString(caption);
        }

        public float getWidth() {
            return GameConstants.wToRelative(width);
        }
    }

    public EmpireSystemOverview(final ScreenManager manager, Stage stage, Skin skin, Rectangle position) {
        this.manager = manager;
        this.skin = skin;
        this.stage = stage;
        xOffset = position.getWidth();
        playerRace = manager.getRaceController().getPlayerRace();

        buttons = new TextButton[numButtons];
        TextButtonStyle style = skin.get("default", TextButtonStyle.class);
        selectedButton = EmpireSystemOverviewFilterType.EMPIREVIEW_SYSTEMS_NORMAL;
        for (int i = 0; i < numButtons; i++) {
            buttons[i] = new TextButton(StringDB.getString(EmpireSystemOverviewFilterType.values()[i].getLabel()),
                    style);
            Rectangle rect = GameConstants.coordsToRelative(60 + i * 180, 730, 180, 35);
            buttons[i].setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
            buttons[i].setUserObject(EmpireSystemOverviewFilterType.values()[i]);

            if (!needEnabled(EmpireSystemOverviewFilterType.values()[i])) {
                buttons[i].setDisabled(true);
                skin.setEnabled(buttons[i], false);
            }

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    TextButton button = (TextButton) event.getListenerActor();
                    if (!button.isDisabled()) {
                        EmpireSystemOverviewFilterType selected = (EmpireSystemOverviewFilterType) event
                                .getListenerActor().getUserObject();
                        setToSelection(selected);
                    }
                }
            });
            stage.addActor(buttons[i]);
        }
        for (TextButton button : buttons)
            button.setVisible(false);

        nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(400, 800, 400, 60);
        nameTable.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
        nameTable
                .add(StringDB.getString("SYSTEM_OVERVIEW_MENUE"), "hugeFont", playerRace.getRaceDesign().clrNormalText);
        nameTable.setVisible(false);

        selectTexture = manager.getAssetManager().get("graphics/ui/listselect.png");
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor = playerRace.getRaceDesign().clrListMarkTextColor;

        systemScrollTable = new VerticalGroup();
        systemScrollTable.align(Align.left);
        systemScrollTable.setTouchable(Touchable.childrenOnly);
        systemScroller = new ScrollPane(systemScrollTable);
        systemScroller.setScrollingDisabled(true, false);
        stage.addActor(systemScroller);
        rect = GameConstants.coordsToRelative(50, 660, 1095, 560);
        systemScrollTable.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        systemScroller.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        systemScroller.setVisible(false);

        headerTable = new Table();
        rect = GameConstants.coordsToRelative(60, 690, 1075, 25);
        headerTable.align(Align.left);
        headerTable.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(headerTable);
        headerTable.setVisible(false);

        systemItems = new Array<Button>();

        clickedSystem = null;
    }

    public void show() {
        nameTable.setVisible(true);

        float resImgWidth = GameConstants.wToRelative(20);
        float resImgPad = GameConstants.wToRelative(5);
        for (TextButton button : buttons) {
            button.setVisible(true);
        }
        headerTable.clear();
        headerTable.setVisible(true);
        for (GlobalHeader gh : GlobalHeader.values()) {
            Label headerLabel = new Label(gh.getCaption(), skin, "largeFont", markColor);
            float width = gh.getWidth();
            if (selectedButton == EmpireSystemOverviewFilterType.EMPIREVIEW_SYSTEMS_RESOURCE && gh == GlobalHeader.NAME)
                width += (resImgWidth + resImgPad);
            headerTable.add(headerLabel).width(width);
        }
        if (selectedButton == EmpireSystemOverviewFilterType.EMPIREVIEW_SYSTEMS_NORMAL) {
            for (NormalHeader nh : NormalHeader.values()) {
                Label headerLabel = new Label(nh.getCaption(), skin, "largeFont", markColor);
                headerTable.add(headerLabel).width(nh.getWidth());
            }
        } else if (selectedButton == EmpireSystemOverviewFilterType.EMPIREVIEW_SYSTEMS_RESOURCE) {
            for (ResourceHeader rh : ResourceHeader.values()) {
                Label headerLabel = new Label(rh.getCaption(), skin, "largeFont", markColor);
                headerTable.add(headerLabel).width(rh.getWidth());
            }
        } else if (selectedButton == EmpireSystemOverviewFilterType.EMPIREVIEW_SYSTEMS_DEFENCE) {
            for (DefenceHeader dh : DefenceHeader.values()) {
                Label headerLabel = new Label(dh.getCaption(), skin, "largeFont", markColor);
                headerTable.add(headerLabel).width(dh.getWidth());
            }
        }

        systemScrollTable.clear();
        systemSelection = null;
        systemItems.clear();
        systemScroller.setVisible(true);

        Array<IntPoint> systems = playerRace.getEmpire().getSystemList();
        for (int i = 0; i < systems.size; i++) {
            StarSystem ss = manager.getUniverseMap().getStarSystemAt(systems.get(i));
            Button.ButtonStyle bs = new Button.ButtonStyle();
            Button button = new Button(bs);
            button.align(Align.left);
            button.setSkin(skin);
            button.add().width(GameConstants.wToRelative(10));
            Array<Label> labels = new Array<Label>();
            for (GlobalHeader gh : GlobalHeader.values()) {
                String text = "";
                if (gh == GlobalHeader.SECTOR)
                    text = ss.getCoordinates().toString();
                else
                    text = ss.getName();
                Label label = new Label(text, skin, "normalFont", Color.WHITE);
                label.setColor(normalColor);
                button.add(label).width(gh.getWidth());
                labels.add(label);
            }

            if (selectedButton == EmpireSystemOverviewFilterType.EMPIREVIEW_SYSTEMS_NORMAL) {
                for (NormalHeader nh : NormalHeader.values()) {
                    String text = "";
                    Color labelColor = new Color(normalColor);
                    boolean addToLabels = true;
                    switch (nh) {
                        case MORAL:
                            Pair<String, Color> p = getMoraleString(ss.getMorale());
                            text = p.getFirst();
                            labelColor = p.getSecond();
                            addToLabels = false;
                            break;
                        case FOOD:
                            int food = ss.getProduction().getFoodProd();
                            text += food;
                            if (food < 0)
                                labelColor = new Color(250 / 255.0f, 0, 0, 1);
                            else
                                labelColor = new Color(0, 250 / 255.0f, 0, 1);
                            addToLabels = false;
                            break;
                        case STORAGE:
                            text += ss.getFoodStore();
                            break;
                        case INDUSTRY:
                            text += ss.getProduction().getIndustryProd();
                            break;
                        case CREDITS:
                            text += ss.getProduction().getCreditsProd();
                            break;
                        case JOB:
                            text = getProdText(ss);
                            if (text.startsWith(StringDB.getString("AUTOBUILD"))) {
                                labelColor = new Color(Color.RED);
                                addToLabels = false;
                            }
                            break;
                    }
                    Label label = new Label(text, skin, "normalFont", Color.WHITE);
                    label.setColor(labelColor);
                    button.add(label).width(nh.getWidth());
                    if (addToLabels)
                        labels.add(label);
                }
            }

            if (selectedButton == EmpireSystemOverviewFilterType.EMPIREVIEW_SYSTEMS_RESOURCE) {
                boolean dist[] = new boolean[ResourceTypes.DERITIUM.getType() + 1];
                Arrays.fill(dist, false);
                int lastID = -1;
                for (int l = 0; l < ss.getAllBuildings().size; l++) {
                    int id = ss.getAllBuildings().get(l).getRunningNumber();
                    if (id != lastID)
                        lastID = id;
                    else
                        continue;

                    BuildingInfo bi = manager.getBuildingInfo(id);
                    for (int k = ResourceTypes.TITAN.getType(); k <= ResourceTypes.DERITIUM.getType(); k++)
                        if (bi.getResourceDistributor(k))
                            dist[k] = true;
                }

                int k = 0;
                for (ResourceHeader nh : ResourceHeader.values()) {
                    String text = "";
                    Color labelColor = new Color(normalColor);
                    Image img = new Image();
                    if (dist[k]) {
                        TextureAtlas uiAtlas = manager.getAssetManager().get("graphics/ui/general_ui.pack");
                        TextureRegion tr = uiAtlas.findRegion(ResourceTypes.fromResourceTypes(k).getImgName());
                        img.setDrawable(new TextureRegionDrawable(tr));
                    }
                    text += ss.getResourceStore(k);
                    Label label = new Label(text, skin, "normalFont", Color.WHITE);
                    label.setColor(labelColor);
                    button.add(img).width(resImgWidth).spaceRight(resImgPad);
                    button.add(label).width(nh.getWidth() - resImgWidth - resImgPad);
                    labels.add(label);
                    k++;
                }
            }

            if (selectedButton == EmpireSystemOverviewFilterType.EMPIREVIEW_SYSTEMS_DEFENCE) {
                int shieldDefenceCount = 0;
                int shieldDefenceOnlineCount = 0;
                int shipDefenceCount = 0;
                int shipDefenceOnlineCount = 0;
                int groundDefenceCount = 0;
                int groundDefenceOnlineCount = 0;
                for (int l = 0; l < ss.getAllBuildings().size; l++) {
                    Building building = ss.getAllBuildings().get(l);
                    int id = building.getRunningNumber();
                    BuildingInfo bi = manager.getBuildingInfo(id);
                    if (bi.getShieldPower() > 0 || bi.getShieldPowerBonus() > 0) {
                        shieldDefenceCount++;
                        if (building.getIsBuildingOnline() || bi.getNeededEnergy() == 0 || bi.getAlwaysOnline())
                            shieldDefenceOnlineCount++;
                    }
                    if (bi.getShipDefend() > 0 || bi.getShipDefendBonus() > 0) {
                        shipDefenceCount++;
                        if (building.getIsBuildingOnline() || bi.getNeededEnergy() == 0 || bi.getAlwaysOnline())
                            shipDefenceOnlineCount++;
                    }
                    if (bi.getGroundDefend() > 0 || bi.getGroundDefendBonus() > 0) {
                        groundDefenceCount++;
                        if (building.getIsBuildingOnline() || bi.getNeededEnergy() == 0 || bi.getAlwaysOnline())
                            groundDefenceOnlineCount++;
                    }
                }

                for (DefenceHeader nh : DefenceHeader.values()) {
                    String text = "";
                    Color labelColor = new Color(normalColor);
                    switch (nh) {
                        case TROOPS:
                            text += ss.getTroops().size;
                            break;
                        case SHIELDPOWER:
                            text = String.format("%d (%d/%d)", ss.getProduction().getShieldPower(),
                                    shieldDefenceOnlineCount, shieldDefenceCount);
                            break;
                        case SHIPDEFEND:
                            text = String.format("%d (%d/%d)", ss.getProduction().getShipDefend(),
                                    shipDefenceOnlineCount, shipDefenceCount);
                            break;
                        case GROUNDDEFEND:
                            text = String.format("%d (%d/%d)", ss.getProduction().getGroundDefend(),
                                    groundDefenceOnlineCount, groundDefenceCount);
                            break;
                        case SCANPOWER:
                            text += ss.getProduction().getScanPower();
                            break;
                    }
                    Label label = new Label(text, skin, "normalFont", Color.WHITE);
                    label.setColor(labelColor);
                    button.add(label).width(nh.getWidth());
                    labels.add(label);
                }
            }

            ActorGestureListener gestureListener = new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    Button b = (Button) event.getListenerActor();
                    markSystemListSelected(b);
                    clickedSystem = getStarSystem(b);
                    if (count >= 2) {
                        manager.getUniverseMap().setSelectedCoordValue(clickedSystem.getCoordinates());
                        manager.setView(ViewTypes.SYSTEM_VIEW);
                    }
                }

                public boolean longPress(Actor actor, float x, float y) {
                    Button b = (Button) actor;
                    markSystemListSelected(b);
                    clickedSystem = getStarSystem(b);
                    if (selectedButton == EmpireSystemOverviewFilterType.EMPIREVIEW_SYSTEMS_NORMAL) {
                        boolean autoBuild = clickedSystem.getAutoBuild();
                        clickedSystem.setAutoBuild(!autoBuild);
                    }
                    show();
                    return true;
                }
            };

            gestureListener.getGestureDetector().setLongPressSeconds(1.0f);
            gestureListener.getGestureDetector().setTapCountInterval(0.6f);
            gestureListener.getGestureDetector().setTapSquareSize(25f);
            button.addListener(gestureListener);
            Pair<StarSystem, Array<Label>> pair = new Pair<StarSystem, Array<Label>>(ss, labels);
            button.setUserObject(pair);
            button.add().width(GameConstants.wToRelative(10));
            systemScrollTable.addActor(button);
            systemItems.add(button);
        }

        stage.draw();
        Button btn = null;
        if (clickedSystem != null) {
            for (Button b : systemItems) {
                if (clickedSystem == getStarSystem(b)) {
                    btn = b;
                }
            }
        }
        if (btn == null) {
            if (systemItems.size > 0) {
                btn = systemItems.get(0);
                clickedSystem = getStarSystem(btn);
            }
        }
        if (btn != null)
            markSystemListSelected(btn);
    }

    public void hide() {
        nameTable.setVisible(false);
        for (TextButton button : buttons)
            button.setVisible(false);
        headerTable.setVisible(false);
        systemScroller.setVisible(false);
    }

    private boolean needEnabled(EmpireSystemOverviewFilterType type) {
        if (type == selectedButton)
            return false;
        return true;
    }

    public void setToSelection(EmpireSystemOverviewFilterType selected) {
        selectedButton = selected;
        for (int i = 0; i < numButtons; i++)
            if (!needEnabled(EmpireSystemOverviewFilterType.values()[i])) {
                buttons[i].setDisabled(true);
                skin.setEnabled(buttons[i], false);
            } else {
                buttons[i].setDisabled(false);
                skin.setEnabled(buttons[i], true);
            }
        hide(); //redraw...
        show();
    }

    @SuppressWarnings("unchecked")
    private void markSystemListSelected(Button b) {
        if (systemSelection != null) {
            Pair<StarSystem, Array<Label>> p = (Pair<StarSystem, Array<Label>>) systemSelection.getUserObject();
            for (Label l : p.getSecond())
                l.setColor(oldColor);
            systemSelection.getStyle().up = null;
            systemSelection.getStyle().down = null;
        }
        if (b == null)
            b = systemSelection;
        Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        Pair<StarSystem, Array<Label>> p = (Pair<StarSystem, Array<Label>>) b.getUserObject();
        if (p.getSecond().size > 0) {
            oldColor = new Color(p.getSecond().get(0).getColor());
            for (Label l : p.getSecond())
                l.setColor(markColor);
        }

        systemSelection = b;
    }

    @SuppressWarnings("unchecked")
    private StarSystem getStarSystem(Button b) {
        Pair<StarSystem, Array<Label>> p = (Pair<StarSystem, Array<Label>>) b.getUserObject();
        return p.getFirst();
    }

    private Pair<String, Color> getMoraleString(int morale) {
        String text = "";
        Color color;
        if (morale > 174) {
            text = StringDB.getString("FANATIC");
            color = new Color(0, 250 / 255.0f, 0, 1);
        } else if (morale > 154) {
            text = StringDB.getString("LOYAL");
            color = new Color(20 / 255.0f, 150 / 255.0f, 20 / 255.0f, 1);
        } else if (morale > 130) {
            text = StringDB.getString("PLEASED");
            color = new Color(20 / 255.0f, 150 / 255.0f, 100 / 255.0f, 1);
        } else if (morale > 99) {
            text = StringDB.getString("SATISFIED");
            color = new Color(150 / 255.0f, 150 / 255.0f, 200 / 255.0f, 1);
        } else if (morale > 75) {
            text = StringDB.getString("APATHETIC");
            color = new Color(160 / 255.0f, 160 / 255.0f, 160 / 255.0f, 1);
        } else if (morale > 49) {
            text = StringDB.getString("ANGRY");
            color = new Color(200 / 255.0f, 100 / 255.0f, 50 / 255.0f, 1);
        } else if (morale > 29) {
            text = StringDB.getString("FURIOUS");
            color = new Color(210 / 255.0f, 80 / 255.0f, 50 / 255.0f, 1);
        } else {
            text = StringDB.getString("REBELLIOUS");
            color = new Color(1.0f, 0, 0, 1);
        }
        text += "(" + morale + ")";
        return new Pair<String, Color>(text, color);
    }

    private String getProdText(StarSystem ss) {
        String text = "";
        int id = ss.getAssemblyList().getAssemblyListEntry(0);
        int roundToBuild = 0;
        int ip = ss.getProduction().getIndustryProd();
        if (id > 0 && id < 1000) {
            if (ip > 0 && !manager.getBuildingInfo(id).getNeverReady()) {
                roundToBuild = Math.round(ss.getAssemblyList().getNeededIndustryInAssemblyList(0)
                        / ((float) ip * (100 + ss.getProduction().getBuildingBuildSpeed()) / 100.0f));
                if (roundToBuild > 1)
                    text = String.format("%s (%d %s)", manager.getBuildingInfo(id).getBuildingName(), roundToBuild,
                            StringDB.getString("ROUNDS"));
                else
                    text = String.format("%s (%d %s)", manager.getBuildingInfo(id).getBuildingName(), roundToBuild,
                            StringDB.getString("ROUND"));
            } else
                text = String.format("%s (? %s)", manager.getBuildingInfo(id).getBuildingName(),
                        StringDB.getString("ROUNDS"));
        } else if (id >= 10000 && id < 20000) {
            if (ss.getProduction().getShipYardEfficiency() > 0 && ip > 0) {
                roundToBuild = Math.round(ss.getAssemblyList().getNeededIndustryInAssemblyList(0)
                        / ((float) ip * ss.getProduction().getShipYardEfficiency() / 100.0f
                                * (100 + ss.getProduction().getShipBuildSpeed()) / 100.0f));
                if (roundToBuild > 1)
                    text = String.format("%s-%s (%d %s)", manager.getShipInfos().get(id - 10000).getShipClass(),
                            StringDB.getString("CLASS"), roundToBuild, StringDB.getString("ROUNDS"));
                else
                    text = String.format("%s-%s (%d %s)", manager.getShipInfos().get(id - 10000).getShipClass(),
                            StringDB.getString("CLASS"), roundToBuild, StringDB.getString("ROUND"));
            } else
                text = String.format("%s-%s (? %s)", manager.getShipInfos().get(id - 10000).getShipClass(),
                        StringDB.getString("CLASS"), StringDB.getString("ROUNDS"));
        } else if (id >= 20000) {
            if (ss.getProduction().getBarrackEfficiency() > 0 && ip > 0) {
                roundToBuild = Math.round(ss.getAssemblyList().getNeededIndustryInAssemblyList(0)
                        / ((float) ip * ss.getProduction().getBarrackEfficiency() / 100.0f
                                * (100 + ss.getProduction().getTroopBuildSpeed()) / 100.0f));
                if (roundToBuild > 1)
                    text = String.format("%s (%d %s)", manager.getTroopInfos().get(id - 20000).getName(), roundToBuild,
                            StringDB.getString("ROUNDS"));
                else
                    text = String.format("%s (%d %s)", manager.getTroopInfos().get(id - 20000).getName(), roundToBuild,
                            StringDB.getString("ROUND"));
            } else
                text = String.format("%s (? %s)", manager.getTroopInfos().get(id - 20000).getName(),
                        StringDB.getString("ROUNDS"));
        } else if (id < 0) {
            int tmp = Math.abs(id);
            if (ip > 0 && !manager.getBuildingInfo(tmp).getNeverReady()) {
                roundToBuild = Math.round(ss.getAssemblyList().getNeededIndustryInAssemblyList(0)
                        / ((float) ip * (100 + ss.getProduction().getUpdateBuildSpeed()) / 100.0f));
                if (roundToBuild > 1)
                    text = String.format("Upg. %s (%d %s)", manager.getBuildingInfo(tmp).getBuildingName(),
                            roundToBuild, StringDB.getString("ROUNDS"));
                else
                    text = String.format("Upg. %s (%d %s)", manager.getBuildingInfo(tmp).getBuildingName(),
                            roundToBuild, StringDB.getString("ROUND"));
            } else
                text = String.format("Upg. %s (? %s)", manager.getBuildingInfo(tmp).getBuildingName(),
                        StringDB.getString("ROUNDS"));
        }
        if (id > 0 && id < 10000 && manager.getBuildingInfo(id).getNeverReady())
            text = String.format("%s (%s)", manager.getBuildingInfo(id).getBuildingName(), StringDB.getString("RUNS"));
        if (ss.getAutoBuild())
            text = StringDB.getString("AUTOBUILD") + ": " + text;
        return text;
    }
}
