package com.lastquestionsoft.lastquestion.ui.mainmenu;

import java.io.FileInputStream;
import java.io.IOException;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Array;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.KryoException;
import com.esotericsoftware.kryo.io.Input;
import com.lastquestionsoft.lastquestion.GamePreferences;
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
                        try {
                            Input input = new Input(new FileInputStream(Gdx.files.getLocalStoragePath() + "/savegame.sav"));
                            Kryo kryo = new Kryo();
                            GamePreferences prefs = kryo.readObject(input, GamePreferences.class);
                            game.setGamePreferences(prefs);
                            game.getRaceController().setPlayerRace(input.readString());
                            game.setGameLoaded(true);
                            input.close();
                            game.showScreen(LoadingScreen.class, true);
                        } catch (IOException e) {
                            System.out.println("Error reading savegame: ");
                            e.printStackTrace();
                        } catch(KryoException e) {
                            System.out.println("Error reading savegame");
                        };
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
