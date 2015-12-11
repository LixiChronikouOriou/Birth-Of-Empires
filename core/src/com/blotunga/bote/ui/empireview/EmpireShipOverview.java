package com.blotunga.bote.ui.empireview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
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
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.ScreenManager;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.ViewTypes;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.Major;
import com.blotunga.bote.ships.ShipHistory;
import com.blotunga.bote.ships.ShipHistoryStruct;
import com.blotunga.bote.ships.ShipHistoryStruct.ShipSortType;
import com.blotunga.bote.starsystem.StarSystem;
import com.blotunga.bote.utils.IntPoint;
import com.blotunga.bote.utils.Pair;

public class EmpireShipOverview {
    final private ScreenManager manager;
    private Stage stage;
    private Skin skin;
    private float xOffset;
    private Major playerRace;
    private TextButton[] buttons;
    private EmpireShipOverviewFilterType selectedButton;
    private int numButtons = EmpireShipOverviewFilterType.values().length;
    private Table nameTable;
    private Color normalColor;
    private Color markColor;
    private Color oldColor;
    private Texture selectTexture;
    private VerticalGroup shipScrollTable;
    private ScrollPane shipScroller;
    private Table headerTable;
    private Button shipSelection = null;
    private Array<Button> shipItems;
    private ShipHistoryStruct clickedShip;
    private Table aliveCount;
    private Table deadCount;
    private ShipSortType oldSortType = null;

    private enum GlobalHeader {
        NAME("NAME", ShipSortType.BY_NAME, 190),
        TYPE("TYPE", ShipSortType.BY_TYPE, 165),
        CLASS("CLASS", ShipSortType.BY_CLASS, 130);

        private String caption;
        private ShipSortType sortType;
        private float width;

        private GlobalHeader(String caption, ShipSortType sortType, float width) {
            this.caption = caption;
            this.width = width;
            this.sortType = sortType;
        }

        public String getCaption() {
            return StringDB.getString(caption);
        }

        public float getWidth() {
            return GameConstants.wToRelative(width);
        }

        public ShipSortType sortType() {
            return sortType;
        }
    }

    private enum AliveHeader {
        CONSTRUCT("CONSTRUCT", ShipSortType.BY_ROUNDBUILD, 65),
        SYSTEM("SYSTEM", ShipSortType.BY_SECTORNAME, 140),
        CURRENT_PLACE("CURRENT_PLACE", ShipSortType.BY_CURRENTSECTOR, 120),
        EXPERIANCE_SHORT("EXPERIANCE_SHORT", ShipSortType.BY_EXP, 40),
        STATUS("STATUS", ShipSortType.BY_TASK, 110),
        TARGET("TARGET", ShipSortType.BY_TARGET, 70);

        private String caption;
        private ShipSortType sortType;
        private float width;

        private AliveHeader(String caption, ShipSortType sortType, float width) {
            this.caption = caption;
            this.width = width;
            this.sortType = sortType;
        }

        public String getCaption() {
            return StringDB.getString(caption);
        }

        public float getWidth() {
            return GameConstants.wToRelative(width);
        }

        public ShipSortType sortType() {
            return sortType;
        }
    }

    private enum LostHeader {
        LOST("LOST", ShipSortType.BY_ROUNDDESTROY, 65),
        SYSTEM("SYSTEM", ShipSortType.BY_SECTORNAME, 140),
        EVENT("EVENT", ShipSortType.BY_DESTROYTYPE, 180),
        STATUS("STATUS", ShipSortType.BY_TASK, 160);

        private String caption;
        private ShipSortType sortType;
        private float width;

        private LostHeader(String caption, ShipSortType sortType, float width) {
            this.caption = caption;
            this.width = width;
            this.sortType = sortType;
        }

        public String getCaption() {
            return StringDB.getString(caption);
        }

        public float getWidth() {
            return GameConstants.wToRelative(width);
        }

        public ShipSortType sortType() {
            return sortType;
        }
    }

    public EmpireShipOverview(final ScreenManager manager, Stage stage, Skin skin, Rectangle position) {
        this.manager = manager;
        this.skin = skin;
        this.stage = stage;
        xOffset = position.getWidth();
        playerRace = manager.getRaceController().getPlayerRace();

        buttons = new TextButton[numButtons];
        TextButtonStyle style = skin.get("default", TextButtonStyle.class);
        selectedButton = EmpireShipOverviewFilterType.CURRENT;
        for (int i = 0; i < numButtons; i++) {
            buttons[i] = new TextButton(StringDB.getString(EmpireShipOverviewFilterType.values()[i].getLabel()), style);
            Rectangle rect = GameConstants.coordsToRelative(100 + i * 460, 730, 180, 35);
            buttons[i].setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
            buttons[i].setUserObject(EmpireShipOverviewFilterType.values()[i]);

            if (!needEnabled(EmpireShipOverviewFilterType.values()[i])) {
                buttons[i].setDisabled(true);
                skin.setEnabled(buttons[i], false);
            }

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    TextButton button = (TextButton) event.getListenerActor();
                    if (!button.isDisabled()) {
                        EmpireShipOverviewFilterType selected = (EmpireShipOverviewFilterType) event.getListenerActor().getUserObject();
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
        nameTable.add(StringDB.getString("SHIP_OVERVIEW_MENUE"), "hugeFont", playerRace.getRaceDesign().clrNormalText);
        nameTable.setVisible(false);

        selectTexture = manager.getAssetManager().get("graphics/ui/listselect.png");
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor = playerRace.getRaceDesign().clrListMarkTextColor;

        shipScrollTable = new VerticalGroup();
        shipScrollTable.align(Align.left);
        shipScrollTable.setTouchable(Touchable.childrenOnly);
        shipScroller = new ScrollPane(shipScrollTable);
        shipScroller.setScrollingDisabled(true, false);
        stage.addActor(shipScroller);
        rect = GameConstants.coordsToRelative(50, 660, 1095, 560);
        shipScroller.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        shipScroller.setVisible(false);

        headerTable = new Table();
        rect = GameConstants.coordsToRelative(60, 690, 1075, 25);
        headerTable.align(Align.left);
        headerTable.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(headerTable);
        headerTable.setVisible(false);

        aliveCount = new Table();
        aliveCount.setSkin(skin);
        rect = GameConstants.coordsToRelative(300, 730, 100, 35);
        aliveCount.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(aliveCount);
        aliveCount.setVisible(false);

        deadCount = new Table();
        deadCount.setSkin(skin);
        rect = GameConstants.coordsToRelative(760, 730, 100, 35);
        deadCount.setBounds((int) (rect.x + xOffset), (int) rect.y, (int) rect.width, (int) rect.height);
        stage.addActor(deadCount);
        deadCount.setVisible(false);

        shipItems = new Array<Button>();

        clickedShip = null;
    }

    public void show() {
        nameTable.setVisible(true);

        for (TextButton button : buttons) {
            button.setVisible(true);
        }
        headerTable.clear();
        headerTable.setVisible(true);

        ActorGestureListener gestureListener = new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                ShipSortType st = ShipSortType.BY_NAME;
                Label l = (Label) event.getListenerActor();
                if (l.getUserObject() instanceof GlobalHeader) {
                    st = ((GlobalHeader) l.getUserObject()).sortType();
                } else if (l.getUserObject() instanceof AliveHeader) {
                    st = ((AliveHeader) l.getUserObject()).sortType();
                } else if (l.getUserObject() instanceof LostHeader) {
                    st = ((LostHeader) l.getUserObject()).sortType();
                }
                ShipHistoryStruct.setSortType(st);
                if (oldSortType != null && oldSortType == st)
                    playerRace.getShipHistory().getShipHistoryArray().reverse();
                else
                    playerRace.getShipHistory().getShipHistoryArray().sort();
                oldSortType = st;
                show();
            }
        };
        gestureListener.getGestureDetector().setTapCountInterval(0.6f);
        gestureListener.getGestureDetector().setTapSquareSize(25f);

        for (GlobalHeader gh : GlobalHeader.values()) {
            Label headerLabel = new Label(gh.getCaption(), skin, "largeFont", markColor);
            headerLabel.setUserObject(gh);
            headerLabel.addListener(gestureListener);
            headerTable.add(headerLabel).width(gh.getWidth());
        }
        if (selectedButton == EmpireShipOverviewFilterType.CURRENT) {
            for (AliveHeader ah : AliveHeader.values()) {
                Label headerLabel = new Label(ah.getCaption(), skin, "largeFont", markColor);
                headerLabel.addListener(gestureListener);
                headerLabel.setUserObject(ah);
                headerTable.add(headerLabel).width(ah.getWidth());
            }
        } else {
            for (LostHeader lh : LostHeader.values()) {
                Label headerLabel = new Label(lh.getCaption(), skin, "largeFont", markColor);
                headerLabel.setUserObject(lh);
                headerLabel.addListener(gestureListener);
                headerTable.add(headerLabel).width(lh.getWidth());
            }
        }

        shipScrollTable.clear();
        shipSelection = null;
        shipItems.clear();
        shipScroller.setVisible(true);

        int numberLive = 0;
        int numberDead = 0;
        ShipHistory hist = playerRace.getShipHistory();
        for (int i = 0; i < hist.getSizeOfShipHistory(); i++) {
            ShipHistoryStruct sh = hist.getShipHistory(i);
            if (hist.isShipAlive(i)) {
                numberLive++;
            } else {
                numberDead++;
            }
            if (hist.isShipAlive(i) && selectedButton == EmpireShipOverviewFilterType.CURRENT) {
                drawShipHistory(sh, hist.isShipAlive(i));
            } else if (!hist.isShipAlive(i) && selectedButton == EmpireShipOverviewFilterType.LOST) {
                drawShipHistory(sh, hist.isShipAlive(i));
            }
        }

        aliveCount.clear();
        aliveCount.setVisible(true);
        String text = String.format("%s: %d", StringDB.getString("SHIPS_TOTAL"), numberLive);
        aliveCount.add(text, "largeFont", normalColor);
        deadCount.clear();
        deadCount.setVisible(true);
        text = String.format("%s: %d", StringDB.getString("SHIPS_LOST"), numberDead);
        deadCount.add(text, "largeFont", normalColor);

        stage.draw();
        Button btn = null;
        if (clickedShip != null) {
            for (Button b : shipItems) {
                if (clickedShip == getShip(b)) {
                    btn = b;
                }
            }
        }
        if (btn == null) {
            if (shipItems.size > 0) {
                btn = shipItems.get(0);
                clickedShip = getShip(btn);
            }
        }
        if (btn != null)
            markshipListSelected(btn);
    }

    public void hide() {
        nameTable.setVisible(false);
        for (TextButton button : buttons)
            button.setVisible(false);
        headerTable.setVisible(false);
        shipScroller.setVisible(false);
        aliveCount.setVisible(false);
        deadCount.setVisible(false);
    }

    private boolean needEnabled(EmpireShipOverviewFilterType type) {
        if (type == selectedButton)
            return false;
        return true;
    }

    public void setToSelection(EmpireShipOverviewFilterType selected) {
        selectedButton = selected;
        for (int i = 0; i < numButtons; i++)
            if (!needEnabled(EmpireShipOverviewFilterType.values()[i])) {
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
    private void markshipListSelected(Button b) {
        if (shipSelection != null) {
            Pair<ShipHistoryStruct, Array<Label>> p = (Pair<ShipHistoryStruct, Array<Label>>) shipSelection
                    .getUserObject();
            shipSelection.getStyle().up = null;
            shipSelection.getStyle().down = null;
            for (Label l : p.getSecond())
                l.setColor(oldColor);
        }
        if (b == null)
            b = shipSelection;
        Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        Pair<ShipHistoryStruct, Array<Label>> p = (Pair<ShipHistoryStruct, Array<Label>>) b.getUserObject();
        if (p.getSecond().size > 0) {
            oldColor = new Color(p.getSecond().get(0).getColor());
            for (Label l : p.getSecond())
                l.setColor(markColor);
        }

        shipSelection = b;
    }

    @SuppressWarnings("unchecked")
    private ShipHistoryStruct getShip(Button b) {
        Pair<ShipHistoryStruct, Array<Label>> p = (Pair<ShipHistoryStruct, Array<Label>>) b.getUserObject();
        return p.getFirst();
    }

    private void drawShipHistory(ShipHistoryStruct sh, boolean isAlive) {
        Button.ButtonStyle bs = new Button.ButtonStyle();
        Button button = new Button(bs);
        button.align(Align.left);
        button.setSkin(skin);
        button.add().width(GameConstants.wToRelative(10));

        Array<Label> labels = new Array<Label>();
        for (GlobalHeader gh : GlobalHeader.values()) {
            String text = "";
            if (gh == GlobalHeader.NAME)
                text = sh.shipName;
            else if (gh == GlobalHeader.CLASS)
                text = sh.shipClass;
            else if (gh == GlobalHeader.TYPE)
                text = sh.shipType;
            Label label = new Label(text, skin, "normalFont", Color.WHITE);
            label.setColor(normalColor);
            button.add(label).width(gh.getWidth());
            labels.add(label);
        }
        if (isAlive) {
            for (AliveHeader ah : AliveHeader.values()) {
                String text = "";
                switch (ah) {
                    case CONSTRUCT:
                        text += sh.buildRound;
                        break;
                    case CURRENT_PLACE:
                        text = sh.currentSector;
                        break;
                    case EXPERIANCE_SHORT:
                        text += sh.experience;
                        break;
                    case STATUS:
                        text = sh.currentTask;
                        break;
                    case SYSTEM:
                        text = sh.sectorName;
                        break;
                    case TARGET:
                        text = sh.target;
                        break;
                }
                Label label = new Label(text, skin, "normalFont", Color.WHITE);
                label.setColor(normalColor);
                button.add(label).width(ah.getWidth());
                labels.add(label);
            }
        } else {
            for (LostHeader lh : LostHeader.values()) {
                String text = "";
                switch (lh) {
                    case EVENT:
                        text = sh.kindOfDestroy;
                        break;
                    case LOST:
                        text += sh.destroyRound;
                        break;
                    case STATUS:
                        text += sh.currentTask;
                        break;
                    case SYSTEM:
                        text += sh.sectorName;
                        break;
                }
                Label label = new Label(text, skin, "normalFont", Color.WHITE);
                label.setColor(normalColor);
                button.add(label).width(lh.getWidth());
                labels.add(label);
            }
        }
        ActorGestureListener gestureListener = new ActorGestureListener() {
            @Override
            public void tap(InputEvent event, float x, float y, int count, int button) {
                Button b = (Button) event.getListenerActor();
                markshipListSelected(b);
                clickedShip = getShip(b);
                if (count >= 2) {
                    IntPoint p = new IntPoint();
                    for (StarSystem ss : manager.getUniverseMap().getStarSystems()) {
                        if (ss.coordsName(true).equals(clickedShip.currentSector))
                            p = ss.getCoordinates();
                    }
                    if (!p.equals(new IntPoint()))
                        manager.getUniverseMap().setSelectedCoordValue(p);
                    manager.setView(ViewTypes.GALAXY_VIEW);
                    if (!p.equals(new IntPoint())) {
                        if (manager.getUniverseMap().getStarSystemAt(p).getIsShipInSector()) {
                            manager.getUniverseMap().getRenderer().showShips(true);
                        } else {
                            manager.getUniverseMap().getRenderer().showPlanets(true);
                        }
                    }
                }
            }
        };

        Pair<ShipHistoryStruct, Array<Label>> pair = new Pair<ShipHistoryStruct, Array<Label>>(sh, labels);
        button.addListener(gestureListener);
        button.setUserObject(pair);
        button.add().width(GameConstants.wToRelative(10));
        shipScrollTable.addActor(button);
        shipItems.add(button);
    }
}
