package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.TextBounds;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.universemap.Planet;
import com.lastquestionsoft.lastquestion.universemap.PlanetType;

public class RightSideBar extends UISidebar {
	private final Label label;
	private final TextureAtlas sunsAtlas;
	private final TextureAtlas planetsAtlas;
	private final Image sunimg;
	private final Array<Image> planetImg;
	private BitmapFont font;
	final float sidebarWidth = Gdx.graphics.getWidth()/8;
	final float sidebarHeight =  Gdx.graphics.getHeight();
	final float largePlanetScale = 13;
	final float smallPlanetScale = 18;
	final float sunScale = 6;
	float sunSize = Gdx.graphics.getHeight()/sunScale;;
	float largePlanetSize = Gdx.graphics.getHeight()/largePlanetScale;
	float smallPlanetSize = Gdx.graphics.getHeight()/smallPlanetScale;


	public RightSideBar(ScreenManager screenManager, Screen parent) {
		super(new Rectangle( Gdx.graphics.getWidth() - Gdx.graphics.getWidth()/8, 0, Gdx.graphics.getWidth()/8, Gdx.graphics.getHeight()), "data/ui/ui_background1.png", screenManager, parent);
		sunsAtlas = new TextureAtlas(Gdx.files.internal("data/star/suns.pack"));
		planetsAtlas = new TextureAtlas(Gdx.files.internal("data/planets/Planets.pack"));

		font = screenManager.getScaledFont();
        skin.add("new-font", font, BitmapFont.class);
        label = new Label("", skin, "new-font", Color.WHITE);
        label.setVisible(false);
        //skin.getFont("default-font").setScale(sidebarHeight/GamePreferences.sceneHeight);

        sunimg = new Image();
        sunimg.setVisible(false);
		sunimg.setBounds(position.x + sidebarWidth/2 - sunSize/2, sunSize/3, sunSize, sunSize);

        stage.addActor(label);
        stage.addActor(sunimg);

		planetImg = new Array<Image>();
		for(int i = 0; i < GamePreferences.planetsInStarSystems; i++) {
			Image img = new Image();
			planetImg.add(img);
			img.setVisible(false);
	        stage.addActor(img);
		}
	}

	public void showStarSystemInfo() {
		if(starsystemInfo != null) {
			label.setText(starsystemInfo.hasStar() ? starsystemInfo.getStar().getName() : starsystemInfo.getName());
			label.setWrap(true);
			label.setAlignment(1);
			label.setVisible(true);
			TextBounds bnd = font.getBounds(label.getText());
			label.setBounds(position.x + sidebarWidth/2 - bnd.width/2, sidebarHeight/36, bnd.width, bnd.height);
			if(starsystemInfo.hasStar()) {
				TextureRegion tex = sunsAtlas.findRegion(starsystemInfo.getStar().getStarType().getSunName());
				sunimg.setDrawable(new TextureRegionDrawable(tex));
				sunimg.setVisible(true);

				for(int i = 0; i < planetImg.size; i++) {
					Image img = planetImg.get(i);
					if(i < starsystemInfo.getPlanets().size)
					{
						Planet p = starsystemInfo.getPlanets().get(i);
						TextureRegion ptex = planetsAtlas.findRegion(p.getType().getPlanetTypeName());
						img.setDrawable(new TextureRegionDrawable(ptex));
						float size = (p.getType() == PlanetType.GAS_GIANT) ? largePlanetSize : smallPlanetSize;

						img.setBounds(position.x + sidebarWidth/2 - size/2,
								      (i > 0) ? (planetImg.get(i - 1).getY() + planetImg.get(i - 1).getHeight() + 5) : sunSize + sunSize/3, size, size);
						img.setVisible(true);
					} else {
						img.setVisible(false);
					}
				}

			} else {
				sunimg.setVisible(false);
				for(int i = 0; i < planetImg.size; i++) {
					planetImg.get(i).setVisible(false);
				}
			}
		}
	}
	@Override
	public void dispose() {
		super.dispose();
		sunsAtlas.dispose();
	}
}
