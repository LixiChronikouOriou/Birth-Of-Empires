package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.TextBounds;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.galaxy.Planet;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;

public class RightSideBar extends UISidebar {
	private final Label sectorLabel;
	private final Label systemLabel;
	private final Label currentPopLabel;
	private final Label maxPopLabel;
	private final TextureAtlas sunsAtlas;
	private final TextureAtlas planetsAtlas;
	private final TextureAtlas starAtlas;
	private final Image sunimg;
	private final Array<Image> planetImg;
	private BitmapFont font;
	final private float sidebarWidth = Gdx.graphics.getWidth()/5.81f;
	final private float sidebarHeight =  Gdx.graphics.getHeight();
	final private  float sunScale = 4;
	private float sunSize = Gdx.graphics.getHeight()/sunScale;
	private Major playerRace;
    private Table scanPowerText;
	final private ShipRenderer shipRenderer;

	public RightSideBar(ScreenManager screenManager, Screen parent) {
		super(new Rectangle( Gdx.graphics.getWidth() - Gdx.graphics.getWidth()/5.81f, 0, Gdx.graphics.getWidth()/5.81f, Gdx.graphics.getHeight()), "", screenManager, parent, false);
		playerRace = (Major)screenManager.getRaceController().getRace(GamePreferences.playerRace);
		setBackground("data/backgrounds/" + playerRace.getPrefix() + "galaxyV3.png");
		sunsAtlas = screenManager.getAssetManager().get("data/star/suns.pack");
		planetsAtlas = screenManager.getAssetManager().get("data/planets/planets.pack");
		starAtlas = screenManager.getAssetManager().get("data/star/StarMaps.pack");

		font = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 45);
		font.setFixedWidthGlyphs("1234567890");
        skin.add("new-font", font, BitmapFont.class);
        sectorLabel = new Label("", skin, "new-font", Color.WHITE);
		sectorLabel.setWrap(true);
		sectorLabel.setAlignment(1);
        sectorLabel.setVisible(false);
        systemLabel = new Label("", skin, "new-font", Color.WHITE);
        systemLabel.setWrap(true);
        systemLabel.setAlignment(1);
        systemLabel.setVisible(false);
        currentPopLabel = new Label("", skin, "new-font", Color.WHITE);
        currentPopLabel.setWrap(true);
        currentPopLabel.setAlignment(1);
        currentPopLabel.setVisible(false);
        maxPopLabel = new Label("", skin, "new-font", Color.WHITE);
        maxPopLabel.setWrap(true);
        maxPopLabel.setAlignment(1);
        maxPopLabel.setVisible(false);

        sunimg = new Image();
        sunimg.setVisible(false);

        stage.addActor(sectorLabel);
        stage.addActor(systemLabel);
        stage.addActor(currentPopLabel);
        stage.addActor(maxPopLabel);
        stage.addActor(sunimg);

		planetImg = new Array<Image>();
		for(int i = 0; i < GamePreferences.planetsInStarSystems; i++) {
			Image img = new Image();
			img.rotateBy(270);
			planetImg.add(img);
			img.setVisible(false);
	        stage.addActor(img);
		}

        BitmapFont smallFont = screenManager.getRacialFont(playerRace.getRaceDesign().fontName, Gdx.graphics.getHeight() / 55);
        smallFont.setFixedWidthGlyphs("1234567890");
        skin.add("smallFont", smallFont, BitmapFont.class);
        scanPowerText = new Table();
        scanPowerText.setSkin(skin);
        scanPowerText.setTransform(true);
        scanPowerText.rotateBy(270);
        stage.addActor(scanPowerText);

        shipRenderer = new ShipRenderer(screenManager, position);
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
							      (i > 0) ? (planetImg.get(i - 1).getY() + planetImg.get(i - 1).getHeight() + 10) : sunimg.getY() + sunSize + sunSize/16, size, size);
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
        scanPowerText.setBounds((int)(position.x + position.getWidth() - offset - 50), (int)(position.getHeight() / 3.9f), 100, 30); //50 is half of the text width
        //FIXME: find a better Y formula
        scanPowerText.setOrigin(scanPowerText.getWidth() / 2, scanPowerText.getHeight() / 2);
    }

	public void showStarSystemInfo() {
		if(starsystemInfo != null) {
            scanPowerText.clear();
			sectorLabel.setText(StringDB.getString("SECTOR") + " " + starsystemInfo.getCoordinates().x + "," + starsystemInfo.getCoordinates().y);
            if(starsystemInfo.getScanned(playerRace.getRaceId())) {
                showScanPowerInfo();
                if(starsystemInfo.getAnomaly() == null)
                	systemLabel.setText(starsystemInfo.getName());
                else
                	systemLabel.setText(StringDB.getString(starsystemInfo.getAnomaly().getType().getMapName()) + " " + starsystemInfo.getCoordinates().toString());

                if(starsystemInfo.getFullKnown(playerRace.getRaceId()) && starsystemInfo.isSunSystem())  {
        			maxPopLabel.setText(StringDB.getString("MAX_HABITANTS") + ": " + String.format("%.3f", starsystemInfo.getMaxInhabitants()) + StringDB.getString("MRD"));
        			maxPopLabel.setVisible(true);
        			currentPopLabel.setText(StringDB.getString("CURRENT_HABITANTS") + ": " + String.format("%.3f", starsystemInfo.getCurrentInhabitants()) + StringDB.getString("MRD"));
        			currentPopLabel.setVisible(true);
                } else {
                	currentPopLabel.setVisible(false);
                	maxPopLabel.setVisible(false);
                }
                if(starsystemInfo.isSunSystem() || (starsystemInfo.getAnomaly() != null)) {
                	systemLabel.setVisible(true);
                } else {
                	hideStarSystemInfo();
                }
            } else {
            	hideStarSystemInfo();
            }
			sectorLabel.setVisible(true);
			TextBounds bnd = font.getBounds(sectorLabel.getText());
			sectorLabel.setBounds(position.x + sidebarWidth/2 - bnd.width/2, (int)(sidebarHeight - sidebarHeight/24), bnd.width, (int)bnd.height);
			bnd = font.getBounds(systemLabel.getText());
			systemLabel.setBounds(position.x + sidebarWidth/2 - bnd.width/2, (int)(sectorLabel.getY() - sectorLabel.getHeight() - bnd.height/4), bnd.width, (int)bnd.height);
			bnd = font.getBounds(maxPopLabel.getText());
			maxPopLabel.setBounds(position.x + sidebarWidth/2 - bnd.width/2, (int)(systemLabel.getY() - systemLabel.getHeight() - bnd.height), bnd.width, (int)bnd.height);
			bnd = font.getBounds(currentPopLabel.getText());
			currentPopLabel.setBounds(position.x + sidebarWidth/2 - bnd.width/2, (int)(maxPopLabel.getY() - maxPopLabel.getHeight() - bnd.height/4), bnd.width, (int)bnd.height);
			if(starsystemInfo.getScanned(playerRace.getRaceId())) {
				if(starsystemInfo.isSunSystem()) {
					TextureRegion tex = sunsAtlas.findRegion(starsystemInfo.getStarType().getSunName());
                    tex.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
					sunimg.setDrawable(new TextureRegionDrawable(tex));
					sunimg.setBounds(position.x + sidebarWidth/2 - sunSize/2, - sunSize/2, sunSize, sunSize);
					sunimg.setVisible(true);
				} else if(starsystemInfo.getAnomaly() != null) {
					TextureRegion tex = starAtlas.findRegion(starsystemInfo.getAnomaly().getType().getName());
                    tex.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
                    tex = new TextureRegion(tex);
                    tex.flip(starsystemInfo.getAnomaly().getFlipHorz(), false);
					sunimg.setDrawable(new TextureRegionDrawable(tex));
					sunimg.setBounds(position.x + sidebarWidth/2 - sunSize/2, sidebarHeight/2 - sunSize/2, sunSize, sunSize);
					sunimg.setVisible(true);
				} else {
					sunimg.setVisible(false);
				}
			} else {
				sunimg.setVisible(false);
			}
			drawPlanets(starsystemInfo.isSunSystem() && starsystemInfo.getFullKnown(playerRace.getRaceId()));
		}
	}
	public void hideStarSystemInfo() {
        systemLabel.setVisible(false);
        currentPopLabel.setVisible(false);
        maxPopLabel.setVisible(false);
		sunimg.setVisible(false);
		for(Image i : planetImg)
			i.setVisible(false);
	}
	public void showShips() {
		if(starsystemInfo != null) {
	        sectorLabel.setVisible(false);
	        shipRenderer.drawShips(starsystemInfo, stage, skin);
		}
	}
	public ShipRenderer getShipRenderer() {
		return shipRenderer;
	}
	@Override
	public void dispose() {
		skin.remove("new-font", BitmapFont.class); //these should not be in the skin as they are freed from the assetManager
		skin.remove("smallFont", BitmapFont.class);
		super.dispose();
	}
}
