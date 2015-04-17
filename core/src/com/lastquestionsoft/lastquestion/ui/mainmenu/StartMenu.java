package com.lastquestionsoft.lastquestion.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.ScreenManager;

public class StartMenu {
	private final Array<TextButton> buttonArray;
	private Skin skin;
	private ScreenManager game;
	private Table table;

	public StartMenu(ScreenManager manager, Stage stage, Skin skin) {
		this.game = manager;
		this.skin = skin;
    	buttonArray = new Array<TextButton>();
    	table = new Table();
		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();
    	table.setBounds(0, 0, w, h);
    	stage.addActor(table);
	}
	public void show() {
		table.clear();
    	for(int i = 0 ; i < MainMenuButtonType.values().length; i++)
    	{
    		TextButton tb = new TextButton(MainMenuButtonType.values()[i].getName(), skin);
    		tb.setUserObject(MainMenuButtonType.values()[i]);
    		tb.addListener(new ActorGestureListener() {
    			@Override
    			public void tap(InputEvent event, float x, float y, int count, int button) {
					MainMenuButtonType type = (MainMenuButtonType)event.getListenerActor().getUserObject();
					if(type == MainMenuButtonType.BTN_EXIT) {
						Gdx.app.exit();
					}
					if(type == MainMenuButtonType.BTN_NEW_GAME) {
						((MainMenu)game.getScreen()).showRaceSelection();
					}
                    if(type == MainMenuButtonType.BTN_LOAD_GAME) {
                    	((MainMenu)game.getScreen()).showLoadMenu();
                    }
				}
			});

    		buttonArray.add(tb);
    		table.add(tb).width(Gdx.graphics.getWidth()/4.3f).height(Gdx.graphics.getHeight()/14.4f).pad(Gdx.graphics.getHeight()/14.4f);
        	table.row();
    	}
    	table.setVisible(true);
	}
	public void hide() {
		table.setVisible(false);
	}
}
