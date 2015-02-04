package com.lastquestionsoft.lastquestion.ui.researchview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.GameConstants;
import com.lastquestionsoft.lastquestion.constants.ResearchType;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Research;

public class ResearchWidget {
	private ResearchOverview parent;
	private ResourceManager manager;
	private Skin skin;
	private Major playerRace;
	private Table widgetTable;
	private ResearchType type;
    private Color normalColor;
	private Array<String> loadedTextures;

	public ResearchWidget(Rectangle rect, ResearchOverview parent, ResourceManager manager, Stage stage, Skin skin, ResearchType rt) {
		this.manager = manager;
		this.parent = parent;
		this.skin = skin;
		this.type = rt;	
		playerRace = manager.getRaceController().getPlayerRace();
		normalColor = playerRace.getRaceDesign().clrNormalText;
		
		loadedTextures = new Array<String>();
		
		widgetTable = new Table();
		widgetTable.setSkin(skin);
		widgetTable.setBounds((int)rect.x, (int)rect.y, (int)rect.width, (int)rect.height);
		widgetTable.setVisible(false);
		stage.addActor(widgetTable);
	}
	public void show() {
		widgetTable.clear();	
		widgetTable.setVisible(true);
		Research research = playerRace.getEmpire().getResearch();
		String text = "";
		if(type != ResearchType.UNIQUE)
			text = research.getResearchInfo().getTechName(type.getType());
		else
			text = research.getResearchInfo().getCurrentResearchComplex().getComplexName();
		widgetTable.add(text, "mediumFont", normalColor);
		widgetTable.row();
		String path = "graphics/research/" + type.getImgName() + ".png";
		Image image = new Image(new TextureRegionDrawable(new TextureRegion(manager.loadTextureImmediate(path))));
		image.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
				Research research = playerRace.getEmpire().getResearch();
				if(count >= 2) {
					research.setLock(type, !research.getLockStatus(type));
					show();
				}
			}
		});
		float imgWidth = GameConstants.wToRelative(120);
		float imgHeight = imgWidth / 1.2f;
		widgetTable.add(image).width((int)imgWidth).height((int)imgHeight);
		widgetTable.row();
		text = research.getLockStatus(type) ? StringDB.getString("LOCKED") : StringDB.getString("UNLOCKED");
		widgetTable.add(text, "mediumFont", Color.WHITE);
		widgetTable.row();
		text = String.format("%s: %d%%", StringDB.getString("PROGRESS"), research.getProgress(type));
		widgetTable.add(text, "mediumFont", normalColor);
		widgetTable.row();
		text = String.format("%s: %d%%", StringDB.getString("ASSIGNMENT"), research.getPercentage(type));
		widgetTable.add(text, "mediumFont", normalColor);
		widgetTable.row();
        Texture texture = manager.getAssetManager().get("graphics/ui/line.png");
        texture.setFilter(TextureFilter.Linear, TextureFilter.Linear); //for some reason Linear filtering looks better for these than mipmaps
		TextureRegion dr = new TextureRegion(texture);
		Button.ButtonStyle bs  = new Button.ButtonStyle();
		Button button = new Button(bs); 
		
		TextButtonStyle minusStyle = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
        minusStyle.up = skin.getDrawable("buttonminus");
        minusStyle.down = skin.getDrawable("buttonminusa");
        minusStyle.over = skin.getDrawable("buttonminus");
        TextButton minusButton = new TextButton("", minusStyle);
        minusButton.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
				Research research = playerRace.getEmpire().getResearch();
				int oldPercentage = research.getPercentage(type);
				int newPercentage = oldPercentage == 0 ? 0 : --oldPercentage;
				research.setPercentage(type, newPercentage);
				if(parent != null)
					parent.redrawWidgets();
				else
					show();
			}
			@Override
			public boolean longPress(Actor actor, float x, float y) {
				Research research = playerRace.getEmpire().getResearch();
				int oldPercentage = research.getPercentage(type);
				int newPercentage = Math.max(0, oldPercentage - 5);
				research.setPercentage(type, newPercentage);
				if(parent != null)
					parent.redrawWidgets();
				else
					show();				
				return true;
			}
        });

        TextButtonStyle plusStyle = new TextButtonStyle(skin.get("default", TextButtonStyle.class));
        plusStyle.up = skin.getDrawable("buttonplus");
        plusStyle.down = skin.getDrawable("buttonplusa");
        plusStyle.over = skin.getDrawable("buttonplus");
        TextButton plusButton = new TextButton("", plusStyle);
        plusButton.addListener(new ActorGestureListener() {
			@Override
			public void tap(InputEvent event, float x, float y, int count, int button) {
				Research research = playerRace.getEmpire().getResearch();
				int oldPercentage = research.getPercentage(type);
				int newPercentage = oldPercentage == 100 ? 100 : ++oldPercentage;
				research.setPercentage(type, newPercentage);
				if(parent != null)
					parent.redrawWidgets();
				else
					show();
			}
			@Override
			public boolean longPress(Actor actor, float x, float y) {
				Research research = playerRace.getEmpire().getResearch();
				int oldPercentage = research.getPercentage(type);
				int newPercentage = Math.min(100, oldPercentage + 5);
				research.setPercentage(type, newPercentage);
				if(parent != null)
					parent.redrawWidgets();
				else
					show();
				return true;
			}
        });
        float bheight = GameConstants.hToRelative(20);
        float bwidth = GameConstants.wToRelative(8);
        button.add(minusButton).width(bwidth*2).height(bheight);
		
        for(int i = 1; i < 101; i+=5){
        	Sprite sprite = new Sprite(dr);
    		Color color;
    		if(i < research.getPercentage(type))
    			color = new Color((250 - i*2.5f)/255.0f, (50 + i*2)/255.0f, 0, 1.0f);
    		else
    			color = new Color(75/255.0f, 75/255.0f, 75/255.0f, 1.0f);
    		sprite.setColor(color);
    		Drawable newDrawable = new SpriteDrawable(sprite);
    		Image img = new Image(newDrawable);
    		img.setUserObject(i+2);
            img.addListener(new ClickListener() {
    			@Override
    	        public void clicked(InputEvent event, float x, float y){
    				int newPercentage = (Integer)event.getListenerActor().getUserObject();
    				Research research = playerRace.getEmpire().getResearch();
    				research.setPercentage(type, newPercentage);
    				if(parent != null)
    					parent.redrawWidgets();
    				else
    					show();
    			}
            });
    		button.add(img).width(bwidth).height(bheight).spaceRight(GameConstants.wToRelative(2));
        }
        button.add(plusButton).width(bwidth*2).height(bheight);	
		widgetTable.add(button);
		loadedTextures.add(path);

	}
	public void hide(){
		widgetTable.setVisible(false);
		for(String path : loadedTextures)
			if(manager.getAssetManager().isLoaded(path))
				manager.getAssetManager().unload(path);
	}
}
