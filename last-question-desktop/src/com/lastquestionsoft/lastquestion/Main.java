package com.lastquestionsoft.lastquestion;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;

public class Main {
	public static void main(String[] args) {
		LwjglApplicationConfiguration cfg = new LwjglApplicationConfiguration();
		cfg.title = "last-question";
		cfg.width = 1280;
		cfg.height = 720;
		cfg.addIcon("data/iconl.png", Files.FileType.Internal);
		cfg.addIcon("data/iconm.png", Files.FileType.Internal);
		cfg.addIcon("data/icons.png", Files.FileType.Internal);
		
		new LwjglApplication(new LastQuestion(), cfg);
	}
}
