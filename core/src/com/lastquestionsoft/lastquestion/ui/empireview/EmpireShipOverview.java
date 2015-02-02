package com.lastquestionsoft.lastquestion.ui.empireview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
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
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ViewTypes;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ships.ShipHistory;
import com.lastquestionsoft.lastquestion.ships.ShipHistoryStruct;
import com.lastquestionsoft.lastquestion.utils.Pair;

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

    private enum GlobalHeader {
    	NAME("NAME", 190),
    	TYPE("TYPE", 165),
    	CLASS("CLASS", 130);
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
    private enum AliveHeader {
    	CONSTRUCT("CONSTRUCT", 65),
    	SYSTEM("SYSTEM", 140),
    	CURRENT_PLACE("CURRENT_PLACE", 120),
    	EXPERIANCE_SHORT("EXPERIANCE_SHORT", 40),
    	STATUS("STATUS", 110),
    	TARGET("TARGET", 70);
    	private String caption;
    	private float width;
    	private AliveHeader(String caption, float width) {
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
    private enum LostHeader {
    	LOST("LOST", 65),
    	SYSTEM("SYSTEM", 140),
    	EVENT("EVENT", 180),
    	STATUS("STATUS", 110);
    	private String caption;
    	private float width;
    	private LostHeader(String caption, float width) {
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

    public EmpireShipOverview(final ScreenManager manager, Stage stage, Skin skin, Rectangle position) {
	    this.manager = manager;
		this.skin = skin;
		this.stage = stage;
		xOffset = position.getWidth();
        playerRace = manager.getRaceController().getPlayerRace();

		buttons = new TextButton[numButtons];
		TextButtonStyle style = skin.get("default", TextButtonStyle.class);
		selectedButton = EmpireShipOverviewFilterType.CURRENT;
		for(int i = 0; i < numButtons; i++) {
            buttons[i] = new TextButton(StringDB.getString(EmpireShipOverviewFilterType.values()[i].getLabel()), style);
            Rectangle rect = GameConstants.coordsToRelative(100 + i * 460, 730, 180, 35);
			buttons[i].setBounds((int)(rect.x + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
			buttons[i].setUserObject(EmpireShipOverviewFilterType.values()[i]);

			if(!needEnabled(EmpireShipOverviewFilterType.values()[i])) {
				buttons[i].setDisabled(true);
				skin.setEnabled(buttons[i], false);
			}

			buttons[i].addListener(new ClickListener() {
				@Override
		        public void clicked(InputEvent event, float x, float y){
					TextButton button = (TextButton)event.getListenerActor();
					if(!button.isDisabled()) {
						EmpireShipOverviewFilterType selected = (EmpireShipOverviewFilterType)event.getListenerActor().getUserObject();
						setToSelection(selected);
					}
				}
			});
			stage.addActor(buttons[i]);
		}
		for(TextButton button : buttons)
			button.setVisible(false);

	    nameTable = new Table();
        Rectangle rect = GameConstants.coordsToRelative(400, 800, 400, 60);
        nameTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
        nameTable.align(Align.center);
        nameTable.setSkin(skin);
        stage.addActor(nameTable);
		nameTable.add(StringDB.getString("SHIP_OVERVIEW_MENUE"), "hugeFont", playerRace.getRaceDesign().clrNormalText);
        nameTable.setVisible(false);

		selectTexture = manager.getAssetManager().get("graphics/ui/listselect.png");
        normalColor = playerRace.getRaceDesign().clrNormalText;
        markColor =  playerRace.getRaceDesign().clrListMarkTextColor;

        shipScrollTable = new VerticalGroup();
        shipScrollTable.align(Align.left);
		shipScroller = new ScrollPane(shipScrollTable);
		shipScroller.setScrollingDisabled(true, false);
		stage.addActor(shipScroller);
		rect = GameConstants.coordsToRelative(110, 660, 975, 560);
		shipScroller.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
		shipScroller.setVisible(false);

		headerTable = new Table();
		rect = GameConstants.coordsToRelative(60, 690, 1075, 25);
		headerTable.align(Align.left);
		headerTable.setBounds((int)(rect.x  + xOffset), (int)rect.y, (int)rect.width, (int)rect.height);
		stage.addActor(headerTable);
		headerTable.setVisible(false);

        shipItems = new Array<Button>();

        clickedShip = null;
	}
	public void show() {
		nameTable.setVisible(true);

		for(TextButton button : buttons) {
			button.setVisible(true);
		}
		headerTable.clear();
		headerTable.setVisible(true);

		for(GlobalHeader gh : GlobalHeader.values()) {
			Label headerLabel = new Label(gh.getCaption(), skin, "largeFont", markColor);
			headerTable.add(headerLabel).width(gh.getWidth());
		}
		if(selectedButton == EmpireShipOverviewFilterType.CURRENT) {
			for(AliveHeader ah : AliveHeader.values()) {
				Label headerLabel = new Label(ah.getCaption(), skin, "largeFont", markColor);
				headerTable.add(headerLabel).width(ah.getWidth());
			}
		} else {
			for(LostHeader lh : LostHeader.values()) {
				Label headerLabel = new Label(lh.getCaption(), skin, "largeFont", markColor);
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
		for(int i = 0; i < hist.getSizeOfShipHistory(); i++) {
			if(hist.isShipAlive(i)) {
				numberLive++;
			} else {
				numberDead++;
			}
	        Button.ButtonStyle bs  = new Button.ButtonStyle();
	        Button button = new Button(bs);
	        button.align(Align.left);
	        button.setSkin(skin);
	        button.add().width(GameConstants.wToRelative(10));
	        Array<Label> labels = new Array<Label>();
	        if(hist.isShipAlive(i) && selectedButton == EmpireShipOverviewFilterType.CURRENT) {
				for(GlobalHeader gh : GlobalHeader.values()) {
		        	String text = "";
		        	//TODO:
		        	Label label = new Label(text, skin, "normalFont", Color.WHITE);
		        	label.setColor(normalColor);
		        	button.add(label).width(gh.getWidth());
		        	labels.add(label);
				}
	        	
	        }

			ActorGestureListener gestureListener = new ActorGestureListener() {
				@Override
				public void tap(InputEvent event, float x, float y, int count, int button) {
					Button b = (Button)event.getListenerActor();
					markshipListSelected(b);
					clickedShip = getShip(b);
					if(count >= 2) {
						//manager.getUniverseMap().setSelectedCoordValue(clickedShip.currentSector);
						manager.setView(ViewTypes.GALAXY_VIEW);
/*						if(.getIsShipInSector()) {
							manager.getUniverseMap().getRenderer().showShips(true);
						} else {
							manager.getUniverseMap().getRenderer().hideShips(true);
						}*/

					}
				}
			};

			button.addListener(gestureListener);
	        Pair<ShipHistoryStruct, Array<Label>> pair = new Pair<ShipHistoryStruct, Array<Label>>(hist.getShipHistory(i), labels);
	        button.setUserObject(pair);
	        button.add().width(GameConstants.wToRelative(10));
			shipScrollTable.addActor(button);
			shipItems.add(button);
		}
		//TODO: draw stuff

		stage.draw();
		Button btn = null;
		if(clickedShip != null) {
			for(Button b : shipItems) {
				if(clickedShip == getShip(b)) {
					btn = b;
				}
			}
		}
		if(btn == null) {
			if(shipItems.size > 0) {
				btn = shipItems.get(0);
				clickedShip = getShip(btn);
			}
		}
		if(btn != null)
			markshipListSelected(btn);
	}
	public void hide(){
		nameTable.setVisible(false);
		for(TextButton button : buttons)
			button.setVisible(false);
		headerTable.setVisible(false);
		shipScroller.setVisible(false);
	}
	private boolean needEnabled(EmpireShipOverviewFilterType type) {
		if(type == selectedButton)
			return false;
		return true;
	}
	public void setToSelection(EmpireShipOverviewFilterType selected) {
		selectedButton = selected;
		for(int i = 0; i < numButtons; i++)
			if(!needEnabled(EmpireShipOverviewFilterType.values()[i])) {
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
		if(shipSelection != null) {
			Pair<ShipHistoryStruct, Array<Label>> p = (Pair<ShipHistoryStruct, Array<Label>>) b.getUserObject();
			shipSelection.getStyle().up = null;
			shipSelection.getStyle().down = null;
			for(Label l: p.getSecond())
				l.setColor(oldColor);
		}
		if(b == null)
			b = shipSelection;
		Image itemSelection = new Image(selectTexture);
        b.getStyle().up = itemSelection.getDrawable();
        b.getStyle().down = itemSelection.getDrawable();
        Pair<ShipHistoryStruct, Array<Label>> p = (Pair<ShipHistoryStruct, Array<Label>>) b.getUserObject();
        if(p.getSecond().size > 0) {
        	oldColor = new Color(p.getSecond().get(0).getColor());
        	for(Label l: p.getSecond())
        		l.setColor(markColor);
        }

        shipSelection = b;
	}
	@SuppressWarnings("unchecked")
	private ShipHistoryStruct getShip(Button b) {
		Pair<ShipHistoryStruct, Array<Label>> p = (Pair<ShipHistoryStruct, Array<Label>>) b.getUserObject();
		return p.getFirst();
	}
}
