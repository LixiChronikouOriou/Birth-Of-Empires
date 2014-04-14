package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.TextBounds;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.lastquestionsoft.lastquestion.GamePreferences;

public class RightSideBar extends UISidebar {
	private Label label;
	private TextureAtlas atlas;
	private Image sunimg;
	private BitmapFont font;
	final float SIDEBAR_WIDTH = Gdx.graphics.getWidth()/8;
	
	public RightSideBar() {
		super(new Rectangle( Gdx.graphics.getWidth() - Gdx.graphics.getWidth()/8, 0, Gdx.graphics.getWidth()/8, Gdx.graphics.getHeight()), "data/ui/ui_background2.png");
		atlas = new TextureAtlas(Gdx.files.internal("data/star/suns.pack"));
		
		final TextButton button = new TextButton("Show names", skin, "default");
        if(GamePreferences.showStarSystemNames)
        	button.setText("Hide names");
        else
        	button.setText("Show names");
        
        button.setWidth(position.width);
        button.setHeight(40f);
        button.setPosition(position.x, Gdx.graphics.getHeight() - 60);
        
        button.addListener(new ClickListener(){
            @Override 
            public void clicked(InputEvent event, float x, float y){
                GamePreferences.showStarSystemNames = !GamePreferences.showStarSystemNames;
                if(GamePreferences.showStarSystemNames)
                	button.setText("Hide names");
                else
                	button.setText("Show names");
            }
        });
        
        label = new Label("", skin);
        label.setVisible(false);        
        font = skin.getFont("default-font");
        
        sunimg = new Image();
        sunimg.setVisible(false);
		sunimg.setBounds(position.x + SIDEBAR_WIDTH/2 - 64, 50, 128, 128);

        stage.addActor(button);
        stage.addActor(label);
        stage.addActor(sunimg);        
	}
	
	public void showStarSystemInfo() {
		if(starsystemInfo != null) {
			label.setText(starsystemInfo.hasStar() ? starsystemInfo.getStar().getName() : starsystemInfo.getName());
			label.setVisible(true);
			TextBounds bnd = font.getBounds(label.getText());
			label.setBounds(position.x + SIDEBAR_WIDTH/2 - bnd.width/2, 20, bnd.width, bnd.height);
			if(starsystemInfo.hasStar()) {
				TextureRegion tiles = atlas.findRegion(starsystemInfo.getStar().getStarType().getSunName());
				sunimg.setDrawable(new TextureRegionDrawable(tiles));
				sunimg.setVisible(true);				
			} else {
				sunimg.setVisible(false);
			}
		}
	}
	@Override
	public void dispose() {
		super.dispose();		
		atlas.dispose();
	}
}
