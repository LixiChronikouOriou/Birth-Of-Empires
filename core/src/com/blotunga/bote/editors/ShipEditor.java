package com.blotunga.bote.editors;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldFilter;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ResearchType;
import com.blotunga.bote.constants.ResourceTypes;
import com.blotunga.bote.constants.ShipSize;
import com.blotunga.bote.constants.ShipType;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ships.ShipInfo;

public class ShipEditor {
    /**
     * Helper class for ManeuverAbility
     */
    class ManeuverAbility {
        int maneuverability;

        public ManeuverAbility(int val) {
            this.maneuverability = val;
        }

        public int toInt() {
            return maneuverability;
        }

        @Override
        public String toString() {
            return ShipInfo.getManeuverabilityAsString(maneuverability);
        }
    }

    /**
     * Helper class for RaceInfo
     */
    class RaceInfo {
        String name;
        int id;

        public RaceInfo(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof RaceInfo)
                return ((RaceInfo) obj).id == id;
            return false;
        }
    }

    private Skin skin;
    private ScreenManager game;
    private Stage stage;
    private ScrollPane shipScroller;
    private Table shipTable;
    private TextButtonStyle styleSmall;
    private TextButton buttonBack;
    private TextButton buttonUpdate;
    private TextureRegion selectTexture;
    private Color normalColor = Color.WHITE;
    private Color markColor = Color.CYAN;
    private Color oldColor;
    private Button shipSelection = null;
    private int selectedItem;
    private Table shipInfoTable;
    private Array<Button> shipItems;

    public ShipEditor(ScreenManager manager, Stage stage, Skin skin) {
        this.game = manager;
        this.skin = skin;
        this.stage = stage;

        shipTable = new Table();
        shipTable.align(Align.top);
        shipScroller = new ScrollPane(shipTable);
        shipScroller.setScrollingDisabled(true, false);
        stage.addActor(shipScroller);
        Rectangle rect = GameConstants.coordsToRelative(5, 800, 260, 790);
        shipScroller.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        shipTable.align(Align.topLeft);
        shipScroller.setVisible(false);

        styleSmall = skin.get("small-buttons", TextButtonStyle.class);
        rect = GameConstants.coordsToRelative(270, 40, 150, 35);
        buttonBack = new TextButton(StringDB.getString("BTN_BACK", true), styleSmall);
        buttonBack.setBounds(rect.x, rect.y, rect.width, rect.height);
        buttonBack.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                ((ResourceEditor) game.getScreen()).show();
            }
        });
        stage.addActor(buttonBack);
        buttonBack.setVisible(false);

        rect = GameConstants.coordsToRelative(500, 40, 150, 35);
        buttonUpdate = new TextButton(StringDB.getString("BTN_UPDATE", true), styleSmall);
        buttonUpdate.setBounds(rect.x, rect.y, rect.width, rect.height);
        buttonUpdate.addListener(new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                saveShipInfo();
                show();
            }
        });
        stage.addActor(buttonUpdate);
        buttonUpdate.setVisible(false);

        selectedItem = -1;
        selectTexture = manager.getUiTexture("listselect");

        shipInfoTable = new Table();
        //shipInfoTable.debugAll();
        rect = GameConstants.coordsToRelative(270, 800, 1130, 760);
        stage.addActor(shipInfoTable);
        shipInfoTable.setBounds((int) rect.x, (int) rect.y, (int) rect.width, (int) rect.height);
        shipInfoTable.align(Align.topLeft);
        shipInfoTable.setVisible(false);
        shipItems = new Array<Button>();
    }

    public void show() {
        shipItems.clear();
        shipTable.clear();
        for (int i = 0; i < game.getShipInfos().size; i++) {
            ShipInfo si = game.getShipInfos().get(i);
            Button.ButtonStyle bs = new Button.ButtonStyle();
            Button button = new Button(bs);
            Label l = new Label(String.format("%03d", si.getID() - 10000) + ": " + si.getShipClass(), skin, "normalFont",
                    normalColor);
            l.setUserObject(new Integer(i));
            l.setEllipsis(true);
            button.add(l).width(shipScroller.getWidth());
            button.setUserObject(l);
            ActorGestureListener gestureListener = new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    Button b = (Button) event.getListenerActor();
                    markShipListSelected(b);
                    selectedItem = getShipIndex(b);
                    show();
                }
            };
            button.addListener(gestureListener);
            shipTable.add(button).align(Align.left);
            shipItems.add(button);
            shipTable.row();
        }
        shipScroller.setVisible(true);
        buttonBack.setVisible(true);
        buttonUpdate.setVisible(true);

        stage.draw();
        Button btn = null;
        if (selectedItem != -1) {
            for (Button b : shipItems) {
                if (selectedItem == getShipIndex(b)) {
                    btn = b;
                }
            }
        }
        if (btn == null) {
            if (shipItems.size > 0) {
                btn = shipItems.get(0);
                selectedItem = getShipIndex(btn);
            }
        }
        if (btn != null)
            markShipListSelected(btn);
        showShipInfo();
    }

    private void showShipInfo() {
        shipInfoTable.clear();
        //shipInfoTable.debugAll();
        if (selectedItem != -1) {
            //first row
            ShipInfo si = game.getShipInfos().get(selectedItem);
            Table table = new Table();
            TextField tf = new TextField(si.getShipClass(), skin);
            tf.setName("SHIPCLASS");
            table.add(tf).width(GameConstants.wToRelative(200));

            tf = new TextField(si.getDescription(), skin);
            tf.setName("DESCRIPTION");
            table.add(tf).width(GameConstants.wToRelative(920)).spaceLeft(GameConstants.wToRelative(10));
            shipInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
            shipInfoTable.row();

            //second row
            table = new Table();
            Label l = new Label("Race: ", skin, "normalFont", normalColor);
            table.add(l).width(GameConstants.wToRelative(90));
            Array<RaceInfo> races = new Array<ShipEditor.RaceInfo>();
            for (int i = 1; i <= 6; i++)
                races.add(new RaceInfo(i, getRaceName(i)));
            races.add(new RaceInfo(255, getRaceName(255)));
            SelectBox<RaceInfo> shipRaceSelect = new SelectBox<RaceInfo>(skin);
            shipRaceSelect.setItems(races);
            shipRaceSelect.setSelected(races.get(races.indexOf(new RaceInfo(si.getRace(), getRaceName(si.getRace())), false)));
            shipRaceSelect.setName("RACE");

            table.add(shipRaceSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(180))
                    .spaceRight(GameConstants.wToRelative(10));

            l = new Label("Type: ", skin, "normalFont", normalColor);
            table.add(l).width(GameConstants.wToRelative(70));
            SelectBox<ShipType> shipTypeSelect = new SelectBox<ShipType>(skin);
            shipTypeSelect.setItems(ShipType.values());
            shipTypeSelect.setSelected(si.getShipType());
            shipTypeSelect.setName("TYPE");
            table.add(shipTypeSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(180))
                    .spaceRight(GameConstants.wToRelative(10));

            l = new Label("Size: ", skin, "normalFont", normalColor);
            table.add(l).width(GameConstants.wToRelative(70));
            SelectBox<ShipSize> shipSizeSelect = new SelectBox<ShipSize>(skin);
            shipSizeSelect.setItems(ShipSize.values());
            shipSizeSelect.setSelected(si.getSize());
            shipSizeSelect.setName("SIZE");
            table.add(shipSizeSelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(130))
                    .spaceRight(GameConstants.wToRelative(10));

            l = new Label("Maneuverability: ", skin, "normalFont", normalColor);
            table.add(l).width(GameConstants.wToRelative(180));
            Array<ManeuverAbility> manuvs = new Array<ShipEditor.ManeuverAbility>();
            for (int i = 0; i < 10; i++)
                manuvs.add(new ManeuverAbility(i));
            SelectBox<ManeuverAbility> shipManeuverabilitySelect = new SelectBox<ManeuverAbility>(skin);
            shipManeuverabilitySelect.setItems(manuvs);
            shipManeuverabilitySelect.setSelected(manuvs.get(si.getManeuverabilty()));
            shipManeuverabilitySelect.setName("MANEUVER");
            table.add(shipManeuverabilitySelect).height(GameConstants.hToRelative(30)).width(GameConstants.wToRelative(180))
                    .spaceRight(GameConstants.wToRelative(10));

            shipInfoTable.add(table).spaceBottom(GameConstants.wToRelative(5));
            shipInfoTable.row();

            //third row
            table = new Table();
            for (int i = 0; i < ResearchType.UNIQUE.getType(); i++) {
                ResearchType rt = ResearchType.fromIdx(i);
                l = new Label(StringDB.getString(rt.getShortName()) + ": ", skin, "normalFont", normalColor);
                table.add(l).width(GameConstants.wToRelative(140));
                tf = new TextField(si.getNeededTechLevel(rt) + "", skin);
                tf.setName(rt.getKey());
                tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                tf.setMaxLength(3);
                table.add(tf).width(GameConstants.wToRelative(40)).spaceRight(GameConstants.wToRelative(10));
            }
            shipInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
            shipInfoTable.row();

            //fourth row
            table = new Table();
            for (int i = 0; i < ResourceTypes.FOOD.getType(); i++) {
                ResourceTypes rt = ResourceTypes.fromResourceTypes(i);
                l = new Label(StringDB.getString(rt.getName()) + ": ", skin, "normalFont", normalColor);
                table.add(l).width(GameConstants.wToRelative(120));
                tf = new TextField(si.getNeededResource(rt.getType()) + "", skin);
                tf.setName(rt.getName());
                tf.setTextFieldFilter(new TextFieldFilter.DigitsOnlyFilter());
                tf.setMaxLength(6);
                if (i == ResourceTypes.DERITIUM.getType())
                    tf.setMaxLength(2);
                table.add(tf).width(GameConstants.wToRelative(60)).spaceRight(GameConstants.wToRelative(10));
            }
            shipInfoTable.add(table).spaceBottom(GameConstants.hToRelative(5));
            shipInfoTable.row();
        }
        shipInfoTable.setVisible(true);
    }

    private String getRaceName(int shipNumber) {
        ArrayMap<String, Major> majors = game.getRaceController().getMajors();
        for (int i = 0; i < majors.size; i++) {
            Major major = majors.getValueAt(i);
            if (shipNumber == major.getRaceShipNumber())
                return major.getName();
        }
        return "Minor Race";
    }

    private String getTextFieldValue(String name) {
        return ((TextField) shipInfoTable.findActor(name)).getText();
    }

    @SuppressWarnings("rawtypes")
    private Object getSelectBoxValue(String name) {
        return ((SelectBox) shipInfoTable.findActor(name)).getSelected();
    }

    private void saveShipInfo() {
        ShipInfo si = game.getShipInfos().get(selectedItem);
        si.setShipClass(getTextFieldValue("SHIPCLASS"));
        si.setDescription(getTextFieldValue("DESCRIPTION"));
        si.setRace(((RaceInfo) getSelectBoxValue("RACE")).getId());
        si.setType((ShipType) getSelectBoxValue("TYPE"));
        si.setSize((ShipSize) getSelectBoxValue("SIZE"));
        si.setManeuverabilty(((ManeuverAbility) getSelectBoxValue("MANEUVER")).toInt());
        for (int i = 0; i < ResearchType.UNIQUE.getType(); i++) {
            ResearchType rt = ResearchType.fromIdx(i);
            si.setResearch(rt, Integer.parseInt(getTextFieldValue(rt.getKey())));
        }
        for (int i = 0; i < ResourceTypes.FOOD.getType(); i++) {
            ResourceTypes rt = ResourceTypes.fromResourceTypes(i);
            si.setNeededResource(rt, Integer.parseInt(getTextFieldValue(rt.getName())));
        }
    }

    public void hide() {
        shipScroller.setVisible(false);
        buttonBack.setVisible(false);
        shipInfoTable.setVisible(false);
        buttonUpdate.setVisible(false);
    }

    private void markShipListSelected(Button b) {
        if (shipSelection != null) {
            shipSelection.getStyle().up = null;
            shipSelection.getStyle().down = null;
            ((Label) shipSelection.getUserObject()).setColor(oldColor);
        }
        if (b == null)
            b = shipSelection;
        Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        oldColor = new Color(((Label) b.getUserObject()).getColor());
        ((Label) b.getUserObject()).setColor(markColor);
        shipSelection = b;
    }

    private int getShipIndex(Button b) {
        return (Integer) (((Label) b.getUserObject()).getUserObject());
    }
}
