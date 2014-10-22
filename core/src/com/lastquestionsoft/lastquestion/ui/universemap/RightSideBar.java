package com.lastquestionsoft.lastquestion.ui.universemap;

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
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.galaxy.Planet;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.ui.UISidebar;

public class RightSideBar extends UISidebar {
	private final Label sectorLabel;
	private final Label systemLabel;
	private final Label currentPopLabel;
	private final Label maxPopLabel;
	private final TextureAtlas sunsAtlas;
	private final TextureAtlas planetsAtlas;
	private final TextureAtlas starAtlas;
	private final TextureAtlas uiAtlas;
	private final Image sunimg;
	private final Array<Image> planetImg;
	final private float sidebarWidth = Gdx.graphics.getWidth()/5.81f;
	final private float sidebarHeight =  Gdx.graphics.getHeight();
	final private  float sunScale = 4;
	private float sunSize = Gdx.graphics.getHeight()/sunScale;
	private Major playerRace;
    private Table scanPowerText;
    private Table resourcesText;
    private Table ownerText;
	final private ShipRenderer shipRenderer;

	public RightSideBar(ScreenManager screenManager, Screen parent) {
		super(new Rectangle( Gdx.graphics.getWidth() - Gdx.graphics.getWidth()/5.81f, 0, Gdx.graphics.getWidth()/5.81f, Gdx.graphics.getHeight()), "", screenManager, parent, false);
		playerRace = (Major)screenManager.getRaceController().getRace(GamePreferences.playerRace);
		setBackground("data/backgrounds/" + playerRace.getPrefix() + "galaxyV3.png");
		sunsAtlas = screenManager.getAssetManager().get("data/star/suns.pack");
		planetsAtlas = screenManager.getAssetManager().get("data/planets/planets.pack");
		starAtlas = screenManager.getAssetManager().get("data/star/StarMaps.pack");
        uiAtlas = screenManager.getAssetManager().get("ui/general_ui.pack");

        sectorLabel = new Label("", skin, "normalFont", Color.WHITE);
		sectorLabel.setWrap(true);
		sectorLabel.setAlignment(1);
        sectorLabel.setVisible(false);
        systemLabel = new Label("", skin, "normalFont", Color.WHITE);
        systemLabel.setWrap(true);
        systemLabel.setAlignment(1);
        systemLabel.setVisible(false);
        currentPopLabel = new Label("", skin, "normalFont", Color.WHITE);
        currentPopLabel.setWrap(true);
        currentPopLabel.setAlignment(1);
        currentPopLabel.setVisible(false);
        maxPopLabel = new Label("", skin, "normalFont", Color.WHITE);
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

        scanPowerText = new Table();
        scanPowerText.setSkin(skin);
        scanPowerText.setTransform(true);
        scanPowerText.rotateBy(270);
        resourcesText = new Table();
        resourcesText.setSkin(skin);
        resourcesText.setTransform(true);
        resourcesText.rotateBy(270);
        ownerText = new Table();
        ownerText.setTransform(true);
        ownerText.rotateBy(270);

        stage.addActor(scanPowerText);
        stage.addActor(resourcesText);
        stage.addActor(ownerText);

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
        scanPowerText.setOrigin(scanPowerText.getWidth() / 2, scanPowerText.getHeight() / 2);
    }

	public void showStarSystemInfo() {
		if(starsystemInfo != null) {
            scanPowerText.clear();
            resourcesText.clear();
            BitmapFont font = skin.getFont("normalFont");
			sectorLabel.setText(StringDB.getString("SECTOR") + " " + starsystemInfo.getCoordinates().x + "," + starsystemInfo.getCoordinates().y);
            if(starsystemInfo.getScanned(playerRace.getRaceId())) {
                showScanPowerInfo();
                if(starsystemInfo.getAnomaly() == null)
                	systemLabel.setText(starsystemInfo.getName());
                else
                	systemLabel.setText(StringDB.getString(starsystemInfo.getAnomaly().getType().getMapName()) + " " + starsystemInfo.getCoordinates().toString());

                if(starsystemInfo.isSunSystem() && starsystemInfo.getKnown(playerRace.getRaceId()))
                {
	                resourcesText.setVisible(true);
	                String text = StringDB.getString("EXISTING_RES") + ":";
	                Rectangle rect = GameConstants.coordsToRelative(0, 265, font.getBounds(text).width + 6*25f, 30);
	                rect.x += position.x;
	                resourcesText.setBounds((int)rect.x, (int)(rect.y + rect.height), rect.width, (int)rect.height);
	                Label textLabel = new Label(text, skin, "normalFont", playerRace.getRaceDesign().clrNormalText);
	                textLabel.setAlignment(Align.left);
	                resourcesText.add(textLabel).align(Align.left).spaceLeft(rect.height);
	                boolean[] res = starsystemInfo.getAvailableResources(false);
	                boolean[] resColonized = starsystemInfo.getAvailableResources(true);

	                for(int i = ResourceTypes.TITAN.getType(); i <= ResourceTypes.DERITIUM.getType(); i++) {
	                	Image resImg = new Image();
	                	ResourceTypes rt = ResourceTypes.fromResourceTypes(i);
	                	if(res[i])
	                		resImg.setDrawable(new TextureRegionDrawable(uiAtlas.findRegion(rt.getImgName())));
	                	if(resColonized[i] == false) {
	                		resImg.setColor(new Color(1, 1, 1, 100/255.0f));
	                	}
	                	resImg.setSize(rect.height*0.75f, rect.height*0.75f);
	                	resImg.setOrigin(resImg.getWidth()/2, resImg.getHeight()/2);
	                	resImg.rotateBy(90);
	                	resourcesText.add(resImg).size(rect.height*0.75f);
	                }
	                resourcesText.setWidth((int)(font.getBounds(text).width + 6* rect.height*0.75f)); //have to set this again as previous calculations are off
                } else {
                	resourcesText.setVisible(false);
                }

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
            	systemLabel.setVisible(true);
            	systemLabel.setText(StringDB.getString("UNKNOWN"));
            }
			sectorLabel.setVisible(true);
			TextBounds bnd = normalFont.getBounds(sectorLabel.getText());
			sectorLabel.setBounds((int)(position.x + sidebarWidth/2 - bnd.width/2), (int)(sidebarHeight - sidebarHeight/24), bnd.width, (int)bnd.height);
			bnd = normalFont.getBounds(systemLabel.getText());
			systemLabel.setBounds((int)(position.x + sidebarWidth/2 - bnd.width/2), (int)(sectorLabel.getY() - sectorLabel.getHeight() - bnd.height/4), bnd.width, (int)bnd.height);
			bnd = normalFont.getBounds(maxPopLabel.getText());
			maxPopLabel.setBounds((int)(position.x + sidebarWidth/2 - bnd.width/2), (int)(systemLabel.getY() - systemLabel.getHeight() - bnd.height), bnd.width, (int)bnd.height);
			bnd = normalFont.getBounds(currentPopLabel.getText());
			currentPopLabel.setBounds((int)(position.x + sidebarWidth/2 - bnd.width/2), (int)(maxPopLabel.getY() - maxPopLabel.getHeight() - bnd.height/4), bnd.width, (int)bnd.height);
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

			//draw name of the owner
			if(starsystemInfo.getScanned(playerRace.getRaceId()) && playerRace.isRaceContacted(starsystemInfo.getOwnerId())
					|| starsystemInfo.getOwnerId().equals(playerRace.getRaceId())) {
				ownerText.setVisible(true);
				Race owner = starsystemInfo.getOwner();
				ownerText.clear();
				if(owner != null) {
					String text = owner.getName();
					Color c;
					if(owner.isMajor())
						c = new Color(((Major)owner).getRaceDesign().clrSector);
					else
						c = Color.WHITE;

					Rectangle rect = GameConstants.coordsToRelative(resourcesText.getHeight(), 265, 180, 35);
					rect.x += position.x;
					ownerText.setBounds((int)rect.x, (int)(rect.y + rect.height), rect.width, (int)rect.height);
					Label textLabel = new Label(text, skin, "hugeFont", c);
					textLabel.setAlignment(Align.center);
					ownerText.add(textLabel).align(Align.center);
				}
			} else
				ownerText.setVisible(false);
		}
	}
	public void hideStarSystemInfo() {
		systemLabel.setVisible(false);
		resourcesText.setVisible(false);
		ownerText.setVisible(false);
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
		super.dispose();
	}
}
