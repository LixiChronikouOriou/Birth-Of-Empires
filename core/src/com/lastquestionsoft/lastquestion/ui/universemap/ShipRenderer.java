package com.lastquestionsoft.lastquestion.ui.universemap;

import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.galaxy.UniverseRenderer;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ships.ShipMap;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.DynamicTextureManager;
import com.lastquestionsoft.lastquestion.utils.Pair;
import com.lastquestionsoft.lastquestion.utils.ScrollEvent;
import com.lastquestionsoft.lastquestion.utils.VerticalScroller;

public class ShipRenderer implements Disposable, ScrollEvent {
	private final TextureAtlas shipAtlas;
	private final TextureAtlas uiAtlas;
	private final TextureAtlas buttonAtlas;
	private final ScreenManager screenManager;
	private Major playerRace;
    private Ships selectedShip = null;
    private Texture shipSelectTexture;
    private VerticalScroller shipScroller;
    private Button oldSelection = null;
    final private float padding = Gdx.graphics.getHeight()/36;
    final private Rectangle position;
    private Pixmap shieldPixmap;
    private TextureRegion shieldRegion;
    private Pixmap hullPixmap;
    private TextureRegion hullRegion;
	private float shipWidth;
	private float shipHeight;
	final private int shipsInPage = 8;
	private int currentPage;
	private int pageCnt;
	private Array<Pair<Button, Ships>> shipImg;
	private TextButton prevButton;
	private TextButton nextButton;
    private Label selectLabel = null;

	public ShipRenderer(ScreenManager screenManager, Rectangle position) {
		this.screenManager = screenManager;
		this.position = position;
		shipWidth = position.width / 2 - padding*2;
		shipHeight = shipWidth * 0.75f;
		shipHeight = Math.round(shipHeight / 20) * 20.0f;
		shipWidth = shipHeight / 0.75f;
		playerRace = (Major)screenManager.getRaceController().getRace(GamePreferences.playerRace);
		shipAtlas = screenManager.getAssetManager().get("data/ships/ships.pack");
		uiAtlas = screenManager.getAssetManager().get("ui/general_ui.pack");
		buttonAtlas = screenManager.getAssetManager().get("ui/" + playerRace.getPrefix() + "ui.pack");

		shieldPixmap = new Pixmap((int)(Gdx.graphics.getWidth()/100.0f), (int)(shipHeight), Format.RGBA8888);
		shieldRegion = new TextureRegion(new Texture(shieldPixmap));
		DynamicTextureManager.register(shieldRegion, shieldPixmap);
		hullPixmap = new Pixmap((int)(Gdx.graphics.getWidth()/100.0f), (int)(shipHeight), Format.RGBA8888);
		hullRegion = new TextureRegion(new Texture(hullPixmap));
		DynamicTextureManager.register(hullRegion, hullPixmap);

		shipImg = new Array<Pair<Button, Ships>>();

        shipSelectTexture = screenManager.getAssetManager().get("ui/shipselect.png");
	}
	public void drawShips(StarSystem starsystemInfo, Stage stage, Skin skin) {
        VerticalGroup scrollTable = new VerticalGroup();
        shipScroller = new VerticalScroller(scrollTable);

		float tableHeight = shipHeight * shipsInPage;
		scrollTable.setBounds(position.x + padding, position.height - tableHeight - padding, position.width - padding*2, tableHeight);

		shipScroller.setBounds(scrollTable.getX(), scrollTable.getY(), scrollTable.getWidth(), scrollTable.getHeight());
		shipScroller.setScrollingDisabled(true, false);
        shipScroller.setEventHandler(this);

        if(!skin.has("shiporderbutton", Sprite.class)) {
        	TextureRegion buttonTex = new TextureRegion(buttonAtlas.findRegion(playerRace.getPrefix() + "button_shiporder"));
        	buttonTex.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        	skin.add("shiporderbutton", new Sprite(buttonTex));
        }
        TextButtonStyle style = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
		style.font = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 55);
        style.fontColor = Color.BLACK;
        style.up = skin.getDrawable("shiporderbutton");
        style.down = skin.newDrawable("shiporderbutton", Color.DARK_GRAY);
        style.over = skin.newDrawable("shiporderbutton", Color.LIGHT_GRAY);

        nextButton = new TextButton(StringDB.getString("BTN_NEXT"), style);
        nextButton.setWidth(shipScroller.getWidth()/2);
        nextButton.setPosition(shipScroller.getX() + shipScroller.getWidth()/2, shipScroller.getY() - nextButton.getHeight() - padding/2);
        nextButton.addListener(new ClickListener() {
    		@Override
            public void clicked(InputEvent event, float x, float y){
                currentPage++;
    			if(currentPage <= pageCnt) {
    				shipScroller.setScrollY(currentPage * shipHeight * shipsInPage);
    				prevButton.setVisible(true);
    			}
    			if(currentPage == pageCnt){
    				nextButton.setVisible(false);
    			}
    		}
        });
        prevButton = new TextButton(StringDB.getString("BTN_BACK"), style);
        prevButton.setWidth(shipScroller.getWidth()/2);
        prevButton.setPosition(shipScroller.getX(), shipScroller.getY() - prevButton.getHeight() - padding/2);
        prevButton.addListener(new ClickListener() {
    		@Override
            public void clicked(InputEvent event, float x, float y){
    			currentPage--;
    			if(currentPage >= 0) {
    				shipScroller.setScrollY(currentPage * shipHeight * shipsInPage);
    				nextButton.setVisible(true);
    			}
    			if(currentPage == 0) {
    				prevButton.setVisible(false);
    			}
    		}
        });

        int cnt = 0;
        pageCnt = 0;
        currentPage = 0;
		for(Iterator<Entry<String, ShipMap>> iter = starsystemInfo.getShipsInSector().entries().iterator(); iter.hasNext();) {
			Entry<String, ShipMap> e = iter.next();
			for(int k = 0; k < e.value.getSize(); k++) {
				for(int j = 0; j < screenManager.getRaceController().getRaces().size; j++)
				{
					String theirRaceId = screenManager.getRaceController().getRaces().getValueAt(j).getRaceId();
					boolean shouldDrawShip = starsystemInfo.shouldDrawShip(playerRace, theirRaceId);
					boolean shouldDrawOutpost = starsystemInfo.shouldDrawOutpost(playerRace, theirRaceId);
					if(shouldDrawShip || shouldDrawOutpost) {
						Ships s = e.value.getAt(k);
						if((!s.isStation() && shouldDrawShip) || (s.isStation() && shouldDrawOutpost) ) {
							cnt++;
							if(cnt % shipsInPage == 0)
								pageCnt++;
							drawShip(scrollTable, s, skin, true);
						}
					}
				}
			}
		}

        stage.addActor(shipScroller);
        if(pageCnt > 0) {
        	stage.addActor(nextButton);
        	stage.addActor(prevButton);
        	prevButton.setVisible(false);
        }
	}
	public void drawShip(final VerticalGroup scrollTable, Ships s, Skin skin, boolean isFleet) {
		boolean bUnknown = (!playerRace.getRaceId().equals(s.getOwnerId()) && (playerRace.isRaceContacted(s.getOwnerId()) == false));
        Button.ButtonStyle bs  = new Button.ButtonStyle();
        Button button = new Button(bs);
		String name = "Unknown";
		if(!bUnknown)
			name = s.getShipClass();
		TextureRegion tex = shipAtlas.findRegion(name);
        tex.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        Image i = new Image(tex);
        Group container = new Group();
		i.setSize(shipWidth, shipHeight);
        i.setName(s.getName());
		container.addActor(i);
		if(isFleet && s.getFleetSize() > 0) {
			Label shipNum = new Label((s.getFleetSize() + 1) + "", skin, "normalFont", Color.WHITE);
			container.addActor(shipNum);
            shipNum.setName(s.getName());
			shipNum.setPosition(0, shipHeight - shipNum.getHeight());
		}

		Label l = new Label(s.getName() + "\n" + s.getShipClass(), skin, "smallFont", Color.WHITE);
        l.setName(s.getName());
		Image experienceImage = new Image();
		switch(s.getExpLevel()) {
			case 1:
				experienceImage.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("xp_beginner")));
				break;
			case 2:
				experienceImage.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("xp_normal")));
				break;
			case 3:
				experienceImage.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("xp_profi")));
				break;
			case 4:
				experienceImage.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("xp_veteran")));
				break;
			case 5:
				experienceImage.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("xp_elite")));
				break;
			case 6:
				experienceImage.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion("xp_legend")));
				break;
		}
		float expImageHeight = experienceImage.getDrawable() == null ? shipHeight : experienceImage.getDrawable().getMinHeight();

		recalcShieldAndHullTexture(s);

		button.add(experienceImage).size(8 * shipHeight/48, expImageHeight).pad(0).space(0).center();
        experienceImage.setName(s.getName());
		button.add(container).size(shipWidth, shipHeight).pad(0).space(0);
        container.setName(s.getName());
        Image hullImage = new Image(hullRegion);
        hullImage.setName(s.getName());
		button.add(hullImage).size(8 * shipHeight/48, shipHeight).pad(0).space(0);
        Image shieldImage = new Image(shieldRegion);
        shieldImage.setName(s.getName());
		button.add(shieldImage).size(8 * shipHeight/48, shipHeight).pad(0).space(0);
		button.add(l).width(shipWidth).pad(0).space(0);
        button.setUserObject(l); //save label to change color when selected
		button.align(Align.top);
        button.setName(s.getName());
        scrollTable.align(Align.top);
        scrollTable.addActor(button);
		shipImg.add(new Pair<Button, Ships>(button, s));
		ActorGestureListener gestureListener = new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
                for(int i = 0; i < shipImg.size; i++) {
					Pair<Button, Ships> p = shipImg.get(i);
					Button b = p.getFirst();
					Ships s = p.getSecond();
					if(event.getTarget().getName().equals(s.getName())) {
                        if(selectedShip != s) {
							selectedShip = s;
                            if(oldSelection != null) {
                                oldSelection.getStyle().up = null;
                                oldSelection.getStyle().down = null;
                            }
                            Image shipSelection = new Image(shipSelectTexture);
                            b.getStyle().up = shipSelection.getDrawable();
                            b.getStyle().down = shipSelection.getDrawable();
							if(screenManager.getScreen() instanceof UniverseRenderer) {
								UniverseRenderer ur = (UniverseRenderer)screenManager.getScreen();
								ur.drawCurrentPath(s.getPath());
							}
                            if(selectLabel != null)
                                selectLabel.setColor(Color.WHITE);
                            selectLabel = ((Label)b.getUserObject());
                            selectLabel.setColor(playerRace.getRaceDesign().clrListMarkTextColor);
                            oldSelection = b;
							System.out.println("Touched: " + s.getName());
						} else {
							if(oldSelection != null) {
								oldSelection.getStyle().up = null;
	                            oldSelection.getStyle().down = null;
	                        	selectLabel.setColor(Color.WHITE);
	                        	oldSelection = null;
	                        	selectedShip = null;
								if(screenManager.getScreen() instanceof UniverseRenderer) {
									UniverseRenderer ur = (UniverseRenderer)screenManager.getScreen();
									ur.clearOldPath();
									ur.showPathImages();
								}
							}
						}
						if(count >= 2) {
							if(s.getOwnerId().equals(GamePreferences.playerRace)) {
								//TODO create fleet view
							}
							System.out.println("Double tapped: " + s.getName());
						}
					}
				}
			}
			@Override
			public boolean longPress(Actor actor, float x, float y) {
				for(int i = 0; i < shipImg.size; i++) {
					Pair<Button, Ships> p = shipImg.get(i);
					Button b = p.getFirst();
					Ships s = p.getSecond();
					if(actor == b) {
						System.out.println("Long pressed: " + s.getName());
					}
				}
				return true;
			}
		};
		button.addListener(gestureListener);
	}
	public void hideShips() {
		for(Pair<Button, Ships> p : shipImg)
			p.getFirst().remove();
		if(shipScroller != null)
			shipScroller.remove();
		shipImg.clear();
		nextButton.setVisible(false);
		prevButton.setVisible(false);
	}
	private void recalcShieldAndHullTexture(Ships s) {
		int shieldPercent = -1;
		int div = 20;
		if (s.getShield().getMaxShield() > 0)
			shieldPercent = s.getShield().getCurrentShield() * div / s.getShield().getMaxShield();
		if(shieldPercent == -1)
			shieldPixmap.setColor(Color.BLACK);
		else
			shieldPixmap.setColor((240 - shieldPercent * 12)/255.0f, 80/255.0f, (shieldPercent*12)/255.0f, 1.0f);
		int pHeight = shieldPixmap.getHeight()/div;
		for(int ii = 0; ii < shieldPercent; ii++) {
			shieldPixmap.fillRectangle(shieldPixmap.getWidth()/10, shieldPixmap.getHeight() - (ii + 1)*pHeight, shieldPixmap.getWidth() - shieldPixmap.getWidth()/5, shieldPixmap.getHeight()/(div+10));
		}
		shieldRegion.setTexture(new Texture(shieldPixmap));

		int hullPercent = -1;
		if (s.getHull().getMaxHull() > 0)
			hullPercent = s.getHull().getCurrentHull() * div / s.getHull().getMaxHull();
		if(hullPercent == -1)
			hullPixmap.setColor(Color.BLACK);
		else
			hullPixmap.setColor((240 - hullPercent * 12)/255.0f, (hullPercent*12)/255.0f, 0, 1.0f);
		for(int ii = 0; ii < hullPercent; ii++) {
			hullPixmap.fillRectangle(hullPixmap.getWidth()/10, hullPixmap.getHeight() - (ii + 1)*pHeight, hullPixmap.getWidth() - hullPixmap.getWidth()/5, hullPixmap.getHeight()/(div+10));
		}
		hullRegion.setTexture(new Texture(hullPixmap));
	}
	public Ships getSelectedShip() {
		return selectedShip;
	}
	public void clearSelectedShip() {
		selectedShip = null;
	}
	@Override
	public void scrollEventY(float pixelsY) {
		currentPage = Math.round(pixelsY / (shipHeight * shipsInPage));
		if(currentPage == pageCnt){
			nextButton.setVisible(false);
		} else {
            nextButton.setVisible(true);
        }
        if (currentPage == 0) {
			prevButton.setVisible(false);
		} else {
            prevButton.setVisible(true);
        }
	}
	@Override
	public void dispose() {
		shieldPixmap.dispose();
		hullPixmap.dispose();
	}
}
