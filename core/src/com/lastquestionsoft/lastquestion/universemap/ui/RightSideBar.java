package com.lastquestionsoft.lastquestion.universemap.ui;

import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.TextBounds;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.galaxy.Planet;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.ships.ShipMap;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.utils.DynamicTextureManager;
import com.lastquestionsoft.lastquestion.utils.GroupWithScissor;
import com.lastquestionsoft.lastquestion.utils.Pair;

public class RightSideBar extends UISidebar implements UIEvent {
	private final Label label;
	private final TextureAtlas sunsAtlas;
	private final TextureAtlas planetsAtlas;
	private final TextureAtlas shipAtlas;
	private final TextureAtlas uiAtlas;
	private final Image sunimg;
	private final Array<Image> planetImg;
	private BitmapFont font;
	final private float sidebarWidth = Gdx.graphics.getWidth()/5.81f;
	final private float sidebarHeight =  Gdx.graphics.getHeight();
	final private  float sunScale = 4;
	private float sunSize = Gdx.graphics.getHeight()/sunScale;
	private Array<Pair<Image, Ships>> shipImg;
	private Major playerRace;
    private Table scanPowerText;
    final private float padding = Gdx.graphics.getHeight()/36;
    private Ships selectedShip = null;
    private Texture shipSelectTexture;
    private ShipScroller shipScroller;
    private Image shipSelection = null;
    private float shipSelectY = 0;
    private float scrollY = 0;
    private GroupWithScissor shipSelectGroup;
    private Pixmap shieldPixmap;
    private TextureRegion shieldRegion;
    private Pixmap hullPixmap;
    private TextureRegion hullRegion;
	final private float shipWidth = sidebarWidth / 2 - padding*2;
	final private float shipHeight = shipWidth * 0.75f;

	public RightSideBar(ScreenManager screenManager, Screen parent) {
		super(new Rectangle( Gdx.graphics.getWidth() - Gdx.graphics.getWidth()/5.81f, 0, Gdx.graphics.getWidth()/5.81f, Gdx.graphics.getHeight()), "", screenManager, parent, false);
		playerRace = (Major)screenManager.getRaceController().getRace(GamePreferences.playerRace);
		setBackground("data/backgrounds/" + playerRace.getPrefix() + "galaxyV3.png");
		sunsAtlas = screenManager.getAssetManager().get("data/star/suns.pack");
		planetsAtlas = screenManager.getAssetManager().get("data/planets/planets.pack");
		shipAtlas = screenManager.getAssetManager().get("data/ships/ships.pack");
		uiAtlas = screenManager.getAssetManager().get("ui/general_ui.pack");

		shieldPixmap = new Pixmap((int)(Gdx.graphics.getWidth()/100.0f), (int)(shipHeight), Format.RGBA8888);
		shieldRegion = new TextureRegion(new Texture(shieldPixmap));
		DynamicTextureManager.register(shieldRegion, shieldPixmap);
		hullPixmap = new Pixmap((int)(Gdx.graphics.getWidth()/100.0f), (int)(shipHeight), Format.RGBA8888);
		hullRegion = new TextureRegion(new Texture(hullPixmap));
		DynamicTextureManager.register(hullRegion, hullPixmap);

		font = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 45);
        skin.add("new-font", font, BitmapFont.class);
        label = new Label("", skin, "new-font", Color.WHITE);
        label.setVisible(false);

        sunimg = new Image();
        sunimg.setVisible(false);
		sunimg.setBounds(position.x + sidebarWidth/2 - sunSize/2, - sunSize/2, sunSize, sunSize);

        stage.addActor(label);
        stage.addActor(sunimg);

		planetImg = new Array<Image>();
		for(int i = 0; i < GamePreferences.planetsInStarSystems; i++) {
			Image img = new Image();
			img.rotateBy(270);
			planetImg.add(img);
			img.setVisible(false);
	        stage.addActor(img);
		}
        shipImg = new Array<Pair<Image, Ships>>();

        shipSelectTexture = screenManager.getAssetManager().get("ui/shipselect.png");

        BitmapFont smallFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 55);
        skin.add("smallFont", smallFont, BitmapFont.class);
        scanPowerText = new Table();
        scanPowerText.setSkin(skin);
        scanPowerText.setTransform(true);
        scanPowerText.rotateBy(270);
        stage.addActor(scanPowerText);
	}
	private void drawPlanets(boolean visible) {
		if(visible) {
			for(int i = 0; i < planetImg.size; i++) {
				Image img = planetImg.get(i);
				if(i < starsystemInfo.getPlanets().size)
				{
					Planet p = starsystemInfo.getPlanets().get(i);
					img.clear();
					TextureRegion ptex = planetsAtlas.findRegion(p.getPlanetGraphicFile());
                    ptex.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
					img.setDrawable(new TextureRegionDrawable(ptex));
					float size = sidebarHeight / p.getSize().getScale();

					img.setBounds(position.x + sidebarWidth/2 - size/2,
							      (i > 0) ? (planetImg.get(i - 1).getY() + planetImg.get(i - 1).getHeight() + 10) : sunimg.getY() + sunSize + sunSize/4, size, size);
					img.setOrigin(img.getWidth()/2, img.getHeight()/2);
					img.setVisible(true);
                    img.addListener(new InputListener() {
                        @Override
                        public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                            for (int i = 0; i < planetImg.size; i++) {
                                Image im = planetImg.get(i);
                                if (event.getListenerActor() == im)
                                    if (starsystemInfo != null) {
                                        System.out.println("Touched: " + starsystemInfo.getPlanet(i).getPlanetName());
                                    }
                            }
                            return true;
                        }
                    });
				} else {
					img.setVisible(false);
				}
			}
		}else {
			for(int i = 0; i < planetImg.size; i++) {
				planetImg.get(i).setVisible(false);
			}
		}
	}

    private void showScanPowerInfo(){
        Color color = new Color(245/255.0f, 0, 0, 1.0f);
        if(starsystemInfo.getScanPower(playerRace.getRaceId()) >= 75)
            color = new Color(0, 245/255.0f, 0, 1.0f);
        else if(starsystemInfo.getScanPower(playerRace.getRaceId()) >= 50)
            color = new Color(50/255.0f, 180/255.0f, 50/255.0f, 1.0f);
        else if(starsystemInfo.getScanPower(playerRace.getRaceId()) >= 25)
            color = new Color(230/255.0f, 230/255.0f, 20/255.0f, 1.0f);
        else if(starsystemInfo.getScanPower(playerRace.getRaceId()) > 0)
            color = new Color(230/255.0f, 100/255.0f, 0, 1.0f);
        scanPowerText.add(StringDB.getString("SCANPOWER") + ": " + starsystemInfo.getScanPower(playerRace.getRaceId()) + "%", "smallFont", color);
        float offset = Gdx.graphics.getWidth()/180f;
        scanPowerText.setBounds(position.x + position.getWidth() - offset - 50, position.getHeight() / 3.9f, 100, 30); //50 is half of the text width
        //FIXME: find a better Y formula
        scanPowerText.setOrigin(scanPowerText.getWidth() / 2, scanPowerText.getHeight() / 2);
    }

	public void showStarSystemInfo() {
		if(starsystemInfo != null) {
            scanPowerText.clear();
            if(starsystemInfo.getScanned(playerRace.getRaceId())) {
                showScanPowerInfo();
                label.setText(starsystemInfo.getName());
            } else
				label.setText(StringDB.getString("SECTOR") + " " + starsystemInfo.getCoordinates().x + "," + starsystemInfo.getCoordinates().y);
			label.setWrap(true);
			label.setAlignment(1);
			label.setVisible(true);
			TextBounds bnd = font.getBounds(label.getText());
			label.setBounds(position.x + sidebarWidth/2 - bnd.width/2, sidebarHeight - sidebarHeight/24, bnd.width, bnd.height);
			drawPlanets(starsystemInfo.isSunSystem() && starsystemInfo.getFullKnown(playerRace.getRaceId()));
			if(starsystemInfo.getScanned(playerRace.getRaceId())) {
				if(starsystemInfo.isSunSystem()) {
					TextureRegion tex = sunsAtlas.findRegion(starsystemInfo.getStarType().getSunName());
                    tex.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
					sunimg.setDrawable(new TextureRegionDrawable(tex));
					sunimg.setVisible(true);
				} else {
					sunimg.setVisible(false);
				}
			} else {
				sunimg.setVisible(false);
			}
		}
	}
	public void hideStarSystemInfo() {
		sunimg.setVisible(false);
		for(Image i : planetImg)
			i.setVisible(false);
	}
	public void hideShips() {
		for(Pair<Image, Ships> p : shipImg)
			p.getFirst().remove();
		if(shipSelection != null)
			shipSelection.remove();
		if(shipScroller != null)
			shipScroller.remove();
		shipImg.clear();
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
		int pHeight = 1 + shieldPixmap.getHeight()/div;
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
	public void showShips() {
		if(starsystemInfo != null) {
			selectedShip = null;
            label.setVisible(false);
            Table scrollTable = new Table();
            shipScroller = new ShipScroller(scrollTable);
            shipSelectGroup = new GroupWithScissor();

			float tableHeight = shipHeight * 8;
			scrollTable.setBounds(position.x + padding, position.height - tableHeight - padding, position.width - padding*2, tableHeight);
			shipSelectGroup.setBounds(scrollTable.getX() - padding/2, scrollTable.getY(), scrollTable.getWidth() + padding, scrollTable.getHeight());
			shipSelectGroup.setCullingArea(new Rectangle(0, 0, scrollTable.getWidth(), scrollTable.getHeight()));

			shipScroller.setBounds(scrollTable.getX(), scrollTable.getY(), scrollTable.getWidth(), scrollTable.getHeight());
			shipScroller.setScrollingDisabled(true, false);
            shipScroller.setEventHandler(this);

            scrollTable.row().pad(padding/2);
			for(Iterator<Entry<String, ShipMap>> iter = starsystemInfo.getShipsInSector().entries().iterator(); iter.hasNext();) {
				Entry<String, ShipMap> e = iter.next();
				for(int k = 0; k < e.value.getSize(); k++) {
					for(int j = 0; j < screenManager.getRaceController().getRaces().size; j++)
					{
						String theirRaceId = screenManager.getRaceController().getRaces().getValueAt(j).getRaceId();
						Major player = screenManager.getRaceController().getMajors().get(GamePreferences.playerRace);
						boolean shouldDrawShip = starsystemInfo.shouldDrawShip(player, theirRaceId);
						boolean sholudDrawOutpost = starsystemInfo.shouldDrawOutpost(player, theirRaceId);
						if(shouldDrawShip || sholudDrawOutpost) {
							Ships s = e.value.getAt(k);
							if((!s.isStation() && shouldDrawShip) || (s.isStation() && sholudDrawOutpost) ) {
								boolean bUnknown = (!player.getRaceId().equals(s.getOwnerId()) && (player.isRaceContacted(s.getOwnerId()) == false));
								String name = "Unknown";
								if(!bUnknown)
									name = s.getShipClass();
								TextureRegion tex = shipAtlas.findRegion(name);
                                tex.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
                                Image i = new Image(tex);
                                Group container = new Group();
								i.setSize(shipWidth, shipHeight);
								container.addActor(i);
								if(s.getFleetSize() > 1) {
									Label shipNum = new Label(s.getFleetSize() + "", skin, "new-font", Color.WHITE);
									container.addActor(shipNum);
									shipNum.setPosition(0, shipHeight - shipNum.getHeight());
								}

								Label l = new Label(s.getName() + "\n" + s.getShipClass(), skin, "smallFont", Color.WHITE);
								Image experienceImage = new Image();
								int a = (int)(Math.random()*7);
								switch(a) {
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

								scrollTable.add(experienceImage).size(8 * shipHeight/48, expImageHeight).pad(0).space(0).center();
								scrollTable.add(container).size(shipWidth, shipHeight).pad(0).space(0);
								scrollTable.add(new Image(hullRegion)).size(8 * shipHeight/48, shipHeight).pad(0).space(0);
								scrollTable.add(new Image(shieldRegion)).size(8 * shipHeight/48, shipHeight).pad(0).space(0);
								scrollTable.add(l).width(shipWidth).pad(0).space(0);
								scrollTable.row().pad(padding/2);

								shipImg.add(new Pair<Image, Ships>(i, s));
								ActorGestureListener gestureListener = new ActorGestureListener() {
									@Override
									public void tap(InputEvent event, float x, float y, int count, int button) {
										for(int i = 0; i < shipImg.size; i++) {
											Pair<Image, Ships> p = shipImg.get(i);
											Image img = p.getFirst();
											Ships s = p.getSecond();
											if(event.getTarget() == img) {
												if(selectedShip != s) {
													selectedShip = s;
													if(shipSelection != null)
														shipSelectGroup.removeActor(shipSelection);
													Vector2 imgpos = img.localToStageCoordinates(new Vector2(0, 0));
													shipSelection = new Image(shipSelectTexture);
													shipSelection.setBounds(padding/2, imgpos.y - shipSelectGroup.getY(), position.getWidth()-padding*2, img.getHeight());
													shipSelection.setTouchable(Touchable.disabled);
													shipSelectY = shipSelection.getY() - scrollY;
													shipSelectGroup.addActor(shipSelection);
													shipSelectGroup.setTouchable(Touchable.disabled);
													System.out.println("Touched: " + s.getName());
												}
												if(count >= 2)
													System.out.println("Double tapped: " + s.getName());
											}
										}
									}
									@Override
									public boolean longPress(Actor actor, float x, float y) {
										for(int i = 0; i < shipImg.size; i++) {
											Pair<Image, Ships> p = shipImg.get(i);
											Image img = p.getFirst();
											Ships s = p.getSecond();
											if(actor == img) {
												System.out.println("Long pressed: " + s.getName());
											}
										}
										return true;
									}
								};
								i.addListener(gestureListener);
							}
						}
					}
				}
			}

            stage.addActor(shipSelectGroup);
            stage.addActor(shipScroller);
		}
	}
	public Ships getSelectedShip() {
		return selectedShip;
	}
	@Override
	public void dispose() {
		skin.remove("new-font", BitmapFont.class); //these should not be in the skin as they are freed from the assetManager
		skin.remove("smallFont", BitmapFont.class);
		shieldPixmap.dispose();
		hullPixmap.dispose();
		super.dispose();
	}
	@Override
	public void scrollEventY(float pixelsY) {
		scrollY = pixelsY;
		//System.out.println(shipSelectGroup.getX() + ":" + shipSelectGroup.getY() + "-" + shipSelectGroup.getWidth() + ":" +shipSelectGroup.getHeight());
		if(shipSelection != null) {
			shipSelection.setY(shipSelectY + pixelsY); //FIXME: add shipselection into a table so that when on top it won't go over
		}
	}
}
