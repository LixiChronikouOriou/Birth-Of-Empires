package com.lastquestionsoft.lastquestion.desktop;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.lastquestionsoft.lastquestion.LastQuestion;

public class DesktopLauncher {
	public static void main (String[] arg) {
		LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
		config.title = "Birth of the Empires";
		config.width = 1440;//1440;//1280;//480;
		config.height = 810;//900;//720;//320;
		config.resizable = false;
        //config.fullscreen = true;
		config.samples = 16;
		config.addIcon("graphics/ui/iconl.png", Files.FileType.Internal);
		config.addIcon("graphics/ui/iconm.png", Files.FileType.Internal);
		config.addIcon("graphics/ui/icons.png", Files.FileType.Internal);
		new LwjglApplication(new LastQuestion(), config);
	}
}