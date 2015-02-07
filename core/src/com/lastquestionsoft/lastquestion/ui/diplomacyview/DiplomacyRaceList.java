package com.lastquestionsoft.lastquestion.ui.diplomacyview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.Sort;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Minor;
import com.lastquestionsoft.lastquestion.races.Race;

import java.util.Comparator;
import java.util.Iterator;

public class DiplomacyRaceList {
    private class RaceCompareByName implements Comparator<Race> {
        @Override
        public int compare(Race o1, Race o2) {
            if (o1.isMajor() && !o2.isMajor())
                return 1;
            if (!o1.isMajor() && o2.isMajor())
                return -1;
            if (!o1.isAlien() && o2.isAlien())
                return 1;
            if (!o2.isAlien() && o1.isAlien())
                return -1;

            return o1.getName().compareTo(o2.getName());
        }
    }
    private class RaceCompareByAgreement implements Comparator<Race> {
        @Override
        public int compare(Race o1, Race o2) {
            if(o1.isMinor() && ((Minor)o1).isSubjugated() && o2.isMinor() && ((Minor)o2).isSubjugated())
                return o1.getName().compareTo(o2.getName());
            if(o1.isMinor() && ((Minor)o1).isSubjugated())
                return 1;
            if(o2.isMinor() && ((Minor)o2).isSubjugated())
                return -1;
            if(playerRace.getAgreement(o1.getRaceId()) == playerRace.getAgreement(o2.getRaceId()))
                return o1.getName().compareTo(o2.getName());
            return playerRace.getAgreement(o1.getRaceId()).getType() < playerRace.getAgreement(o2.getRaceId()).getType() ? 1 : -1;
        }
    }

    public enum SortType {
        BY_NAME,
        BY_AGREEMENT
    }

    private Skin skin;
    private ScreenManager manager;
    private Stage stage;
    private Major playerRace;
    private Color normalColor;
    private Color markColor;
    private Color markPenColor;
    private Color oldColor;
    private Texture selectTexture;
    private SortType sortType;

    private ScrollPane racesListPane;
    private VerticalGroup racesListTable;
    private Array<Race> raceList;
    private Race clickedRace;
    private Button raceSelection = null;
    private Array<Button> raceItems;

    public DiplomacyRaceList(ScreenManager manager, Stage stage, Skin skin, float xOffset, float yOffset) {
        this.manager = manager;
        this.stage = stage;
        this.skin = skin;
        playerRace = manager.getRaceController().getPlayerRace();
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;
        markPenColor = playerRace.getRaceDesign().clrListMarkPenColor;

        selectTexture = manager.getAssetManager().get("graphics/ui/listselect.png");

        racesListTable = new VerticalGroup();
        racesListTable.align(Align.topLeft);

        racesListPane = new ScrollPane(racesListTable);
        Rectangle rect = GameConstants.coordsToRelative(15, 535, 148, 455);
        racesListPane.setBounds((int) (rect.x + xOffset), (int) (rect.y + yOffset), (int) rect.width, (int) rect.height);
        racesListPane.setScrollingDisabled(true, false);
        stage.addActor(racesListPane);
        racesListPane.setVisible(false);

        raceList = new Array<Race>();
        sortType = SortType.BY_NAME;
        clickedRace = null;
        raceItems = new Array<Button>();

    }
    private void refreshInfo() {
        raceList.clear();
        Array<Major> majorl = new Array<Major>();
        Array<Minor> minorl = new Array<Minor>();
        ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
        ObjectMap<String, Minor> minors = manager.getRaceController().getMinors();

        for(int i = 0; i < majors.size; i++)
            if(playerRace.isRaceContacted(majors.getKeyAt(i)) && majors.getValueAt(i).getEmpire().countSystems() > 0)
                majorl.add(majors.getValueAt(i));

        for(Iterator<ObjectMap.Entry<String, Minor>> iter = minors.entries().iterator(); iter.hasNext();) {
            ObjectMap.Entry<String, Minor> e = iter.next();
            if(playerRace.isRaceContacted(e.key))
                minorl.add(e.value);
        }
        if(sortType == SortType.BY_NAME) {
            Sort sortByName = new Sort();
            sortByName.sort(majorl, new RaceCompareByName());
            sortByName.sort(minorl, new RaceCompareByName());
        }
        raceList.addAll(majorl);
        raceList.addAll(minorl);
        if(sortType == SortType.BY_AGREEMENT) {
            Sort sortByAgr = new Sort();
            sortByAgr.sort(raceList, new RaceCompareByAgreement());
        }
    }
    public void showRaceList() {
        int pad = (int)GameConstants.wToRelative(7);
        refreshInfo();

        raceItems.clear();
        racesListTable.clear();

        for(int i = 0; i < raceList.size; i++) {
            Race race = raceList.get(i);
            Button.ButtonStyle bs = new Button.ButtonStyle();
            Button button = new Button(bs);
            button.align(Align.left);
            Label rlabel = new Label(race.getName(), skin, "normalFont", Color.WHITE);
            rlabel.setColor(normalColor);
            rlabel.setUserObject(race);
            button.setUserObject(rlabel);
            button.add().width(pad);
            button.add(rlabel).width((int) (racesListPane.getWidth() - pad * 2));
            button.add().width(pad);
            ActorGestureListener gestureListener = new ActorGestureListener() {
                @Override
                public void tap(InputEvent event, float x, float y, int count, int button) {
                    Button b = (Button)event.getListenerActor();
                    markRaceListSelected(b);
                    clickedRace = getRaces(b);
                    System.out.println(clickedRace.getName());
                }
            };
            button.addListener(gestureListener);
            if(sortType == SortType.BY_NAME) {
                boolean drawLine = false;
                if (race.isAlien()) {
                    if (i != 0 && !raceList.get(i - 1).isAlien()) {
                        drawLine = true;
                    }
                } else if(race.isMinor()) {
                    if (i != 0 && !raceList.get(i - 1).isMinor()) {
                        drawLine = true;
                    }
                }
                if(drawLine) {
                    Table table = new Table();
                    Texture tex = manager.getAssetManager().get("graphics/ui/line.png", Texture.class);
                    Sprite sp = new Sprite(tex);
                    sp.setColor(markPenColor);
                    Drawable newDrawable = new SpriteDrawable(sp);
                    Image img = new Image(newDrawable);
                    table.add(img).height((int) GameConstants.hToRelative(3)).width((int) racesListPane.getWidth());
                    racesListTable.addActor(table);
                }
            }
            racesListTable.addActor(button);
        }
        racesListPane.setVisible(true);

        stage.draw();
        Button btn = null;
        if(clickedRace != null) {
            for(Button b : raceItems) {
                if(clickedRace == getRaces(b)) {
                    btn = b;
                }
            }
        }
        if(btn != null)
            markRaceListSelected(btn);
    }
    public void hide(){
        racesListPane.setVisible(false);
    }
    private void markRaceListSelected(Button b) {
        if(raceSelection != null) {
            raceSelection.getStyle().up = null;
            raceSelection.getStyle().down = null;
            ((Label)raceSelection.getUserObject()).setColor(oldColor);
        }
        if(b == null)
            b = raceSelection;
        Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        oldColor = new Color(((Label)b.getUserObject()).getColor());
        ((Label)b.getUserObject()).setColor(markColor);
        raceSelection = b;
    }
    private Race getRaces(Button b) {
        return (Race)((Label)b.getUserObject()).getUserObject();
    }
}
