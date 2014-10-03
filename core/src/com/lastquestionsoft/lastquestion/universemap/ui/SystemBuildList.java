package com.lastquestionsoft.lastquestion.universemap.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Align;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;

public class SystemBuildList implements ScrollEvent {
	private StarSystem starSystem;
	private Table scrollTable;
	private VerticalScroller scroller;
	private Stage stage;

	public SystemBuildList(StarSystem starSystem, Stage stage, Skin skin, Rectangle position) {
		this.starSystem = starSystem;
		this.stage = stage;
		scrollTable = new Table();
		scrollTable.align(Align.top);
		scrollTable.setSkin(skin);
		float width = 420/1440.0f * Gdx.graphics.getWidth();
		float height = 650/1440.0f * Gdx.graphics.getHeight();
		float x = position.width + 370/1440.0f * Gdx.graphics.getWidth();
		float y = 650/810.0f * Gdx.graphics.getHeight() - height;
		float vpadding = 80/1440.0f * Gdx.graphics.getWidth();
		scroller = new VerticalScroller(scrollTable);
		scroller.setEventHandler(this);
		scroller.setScrollingDisabled(true, false);
		scroller.setBounds(x, y, width, height);
		BitmapFont font = skin.getFont("normalFont");
		for(int i = 0; i < 100; i++) {
			String text = "My Text";
			scrollTable.add(text, "normalFont", Color.WHITE).pad(0).spaceLeft(0).spaceBottom((int)(height/25));
			String number = i + "";
			scrollTable.add(number, "normalFont", Color.WHITE).pad(0).spaceLeft((int)(width - font.getBounds(text).width - font.getBounds(number).width - vpadding)).spaceBottom((int)(height/25));
			scrollTable.row();
		}
		scrollTable.debug();
		scroller.debug();
		stage.addActor(scroller);
	}

	@Override
	public void scrollEventY(float pixelsY) {
		//TODO:
	}
}
